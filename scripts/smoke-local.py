#!/usr/bin/env python3
"""Exercise real local authentication and a BPMN approval using disposable validation records.

Requires the initialized local database and running backend. Creates clearly named
validation records (form, model and completed instance), retained for inspection.
Never use against production. Tokens/passwords are never printed.
"""
from pathlib import Path
import json
import time
import uuid
import urllib.request
import urllib.error

ROOT = Path(__file__).resolve().parents[1]
BASE = 'http://127.0.0.1:48080/admin-api'


def main():
    credentials = dict(line.split('=', 1) for line in (ROOT / '.env').read_text().splitlines()
                       if line and not line.startswith('#'))
    token = None

    def request(path, method='GET', data=None, authenticated=True, tenant='1', success=True):
        headers = {'Content-Type': 'application/json', 'tenant-id': tenant}
        if authenticated and token:
            headers['Authorization'] = 'Bearer ' + token
        req = urllib.request.Request(BASE + path, method=method, headers=headers,
                                     data=json.dumps(data).encode() if data is not None else None)
        try:
            response = urllib.request.urlopen(req, timeout=30)
        except urllib.error.HTTPError as error:
            response = error
        body = json.loads(response.read())
        if success:
            assert body['code'] == 0, f'{method} {path}: code={body.get("code")}, message={body.get("msg")}'
            return body['data']
        return body

    denied = request('/system/auth/get-permission-info', authenticated=False, success=False)
    assert denied['code'] == 401, 'Anonymous access must be rejected'
    bad = request('/system/auth/login', 'POST', {'username': 'admin', 'password': uuid.uuid4().hex[:16]},
                  authenticated=False, success=False)
    assert bad['code'] == 1_002_000_000, 'Incorrect password must be rejected'
    login = request('/system/auth/login', 'POST', {'username': 'admin', 'password': credentials['ADMIN_PASSWORD']},
                    authenticated=False)
    token = login['accessToken']
    permissions = request('/system/auth/get-permission-info')
    assert permissions['menus'], 'Seeded navigation must be returned'
    assert any(menu['path'] == '/bpm' for menu in permissions['menus']), 'Workflow navigation is required'
    isolated = request('/bpm/form/page?pageNo=1&pageSize=10', tenant='999999', success=False)
    assert isolated['code'] != 0, 'A different tenant header must not reuse this session'
    dictionaries = request('/system/dict-data/simple-list')
    assert any(row['dictType'] == 'user_type' and str(row['value']) == '2' for row in dictionaries)
    print('PASS authentication, rejected credentials, navigation, tenant-header isolation and dictionaries')

    key = 'validation_' + uuid.uuid4().hex
    form = request('/bpm/form/create', 'POST', {
        'name': 'Validation - approval form', 'status': 0,
        'conf': json.dumps({'labelPosition': 'top'}),
        'fields': [json.dumps({'type': 'input', 'field': 'summary', 'title': 'Validation summary'})]
    })
    xml = f'''<?xml version="1.0" encoding="UTF-8"?>
<definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL"
 xmlns:flowable="http://flowable.org/bpmn" targetNamespace="http://ruoyi.example/validation">
 <process id="{key}" name="Validation - approval" isExecutable="true">
  <startEvent id="StartEvent"/>
  <sequenceFlow id="flow1" sourceRef="StartEvent" targetRef="Approval"/>
  <userTask id="Approval" name="Validation approval">
   <extensionElements>
    <flowable:candidateStrategy>30</flowable:candidateStrategy>
    <flowable:candidateParam>1</flowable:candidateParam>
    <flowable:approveType>1</flowable:approveType>
    <flowable:assignStartUserHandlerType>1</flowable:assignStartUserHandlerType>
   </extensionElements>
  </userTask>
  <sequenceFlow id="flow2" sourceRef="Approval" targetRef="EndEvent"/>
  <endEvent id="EndEvent"/>
 </process>
</definitions>'''
    model_id = request('/bpm/model/create', 'POST', {
        'key': key, 'name': 'Validation - approval', 'type': 10, 'formType': 10,
        'formId': form, 'visible': True, 'managerUserIds': [1], 'startUserIds': [],
        'startDeptIds': [], 'bpmnXml': xml, 'allowCancelRunningProcess': True
    })
    request('/bpm/model/deploy?id=' + model_id, 'POST')
    definition = request('/bpm/process-definition/get?key=' + key)['id']
    instance = request('/bpm/process-instance/create', 'POST', {
        'processDefinitionId': definition, 'variables': {'summary': 'Local end-to-end validation'}
    })
    tasks = request('/bpm/task/todo-page?pageNo=1&pageSize=100')['list']
    matching = [task for task in tasks if task['processInstanceId'] == instance]
    assert len(matching) == 1, 'Started instance must have exactly one pending approval'
    request('/bpm/task/approve', 'PUT', {'id': matching[0]['id'], 'reason': 'Validation passed', 'variables': {}})
    completed = request('/bpm/process-instance/get?id=' + instance)
    assert completed['status'] == 2, 'Approval must finish the actual engine instance'
    tasks = request('/bpm/task/todo-page?pageNo=1&pageSize=100')['list']
    assert all(task['processInstanceId'] != instance for task in tasks)
    messages = []
    for _ in range(10):
        messages = request('/system/notify-message/my-page?pageNo=1&pageSize=100')['list']
        if any(instance in str(message.get('templateParams', {})) for message in messages):
            break
        time.sleep(0.3)
    related = [message for message in messages if instance in str(message.get('templateParams', {}))]
    assert {message['templateCode'] for message in related} >= {'bpm_task_assigned', 'bpm_process_instance_approve'}, 'Assignment and completion notifications must persist'
    print('PASS dynamic form, model deployment, workflow start, pending task, approval, completed state and station notifications')
    print('Validation records retained locally for inspection:', model_id, instance)


if __name__ == '__main__':
    main()

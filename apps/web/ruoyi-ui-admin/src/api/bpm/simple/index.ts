import request from '@/config/axios'

/**
 * 更新流程精简模型。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateBpmSimpleModel = async (data) => {
  return await request.post({
    url: '/bpm/model/simple/update',
    data: data
  })
}

/**
 * 获取流程精简模型。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回流程精简模型
 * @since 1.0.0
 */
export const getBpmSimpleModel = async (id) => {
  return await request.get({
    url: '/bpm/model/simple/get?id=' + id
  })
}

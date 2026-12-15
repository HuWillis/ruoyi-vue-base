/**
 * 将XML文本解析为文档对象。
 *
 * @param xmlStr - XML字符串
 * @returns 解析后的XML文档
 * @since 1.0.0
 */
function xmlStr2XmlObj(xmlStr) {
  let xmlObj = {}
  if (document.all) {
    const xmlDom = new window.ActiveXObject('Microsoft.XMLDOM')
    xmlDom.loadXML(xmlStr)
    xmlObj = xmlDom
  } else {
    xmlObj = new DOMParser().parseFromString(xmlStr, 'text/xml')
  }
  return xmlObj
}

/**
 * 将XML文档转换为JSON数据。
 *
 * @param xml - 流程定义的XML文本
 * @since 1.0.0
 */
function xml2json(xml) {
  try {
    let obj = {}
    if (xml.children.length > 0) {
      for (let i = 0; i < xml.children.length; i++) {
        const item = xml.children.item(i)
        const nodeName = item.nodeName
        if (typeof obj[nodeName] == 'undefined') {
          obj[nodeName] = xml2json(item)
        } else {
          if (typeof obj[nodeName].push == 'undefined') {
            const old = obj[nodeName]
            obj[nodeName] = []
            obj[nodeName].push(old)
          }
          obj[nodeName].push(xml2json(item))
        }
      }
    } else {
      obj = xml.textContent
    }
    return obj
  } catch (e) {
    console.log(e.message)
  }
}

/**
 * 递归转换XML节点及属性。
 *
 * @param xml - 流程定义的XML文本
 * @returns 递归转换XML节点及属性的结果
 * @since 1.0.0
 */
function xmlObj2json(xml) {
  const xmlObj = xmlStr2XmlObj(xml)
  console.log(xmlObj)
  let jsonObj = {}
  if (xmlObj.childNodes.length > 0) {
    jsonObj = xml2json(xmlObj)
  }
  return jsonObj
}

export default xmlObj2json

/**
 * 在指定浏览器窗口打开链接。
 *
 * @param url - 访问地址
 * @param opt - 可选配置
 * @since 1.0.0
 */
export const openWindow = (
  url: string,
  opt?: {
    /**
     * 目标对象。
     *
     * @since 1.0.0
     */
    target?: '_self' | '_blank' | string
    /**
     * 是否启用 noopener。
     *
     * @since 1.0.0
     */
    noopener?: boolean
    /**
     * 是否启用 noreferrer。
     *
     * @since 1.0.0
     */
    noreferrer?: boolean
  }
) => {
  const { target = '__blank', noopener = true, noreferrer = true } = opt || {}
  const feature: string[] = []

  noopener && feature.push('noopener=yes')
  noreferrer && feature.push('noreferrer=yes')

  window.open(url, target, feature.join(','))
}

/**
 * 将数据地址转换为二进制对象。
 *
 * @param base64Buf - 基础64Buf
 * @returns 数据地址对应的二进制内容
 * @since 1.0.0
 */
export const dataURLtoBlob = (base64Buf: string): Blob => {
  const arr = base64Buf.split(',')
  const typeItem = arr[0]
  const mime = typeItem.match(/:(.*?);/)![1]
  const bstr = window.atob(arr[1])
  let n = bstr.length
  const u8arr = new Uint8Array(n)
  while (n--) {
    u8arr[n] = bstr.charCodeAt(n)
  }
  return new Blob([u8arr], { type: mime })
}

/**
 * 读取远程内容并转换为Base64数据。
 *
 * @param url - 访问地址
 * @param mineType - 文件媒体类型
 * @returns 编码后的资源内容
 * @since 1.0.0
 */
export const urlToBase64 = (url: string, mineType?: string): Promise<string> => {
  return new Promise((resolve, reject) => {
    let canvas = document.createElement('CANVAS') as Nullable<HTMLCanvasElement>
    const ctx = canvas!.getContext('2d')

    const img = new Image()
    img.crossOrigin = ''
    img.onload = function () {
      if (!canvas || !ctx) {
        return reject()
      }
      canvas.height = img.height
      canvas.width = img.width
      ctx.drawImage(img, 0, 0)
      const dataURL = canvas.toDataURL(mineType || 'image/png')
      canvas = null
      resolve(dataURL)
    }
    img.src = url
  })
}

/**
 * 通过远程文件地址发起下载。
 *
 * @param url - 访问地址
 * @param filename - 文件名
 * @param mime - 媒体类型
 * @param bom - 是否写入字节顺序标记
 * @since 1.0.0
 */
export const downloadByOnlineUrl = (
  url: string,
  filename: string,
  mime?: string,
  bom?: BlobPart
) => {
  urlToBase64(url).then((base64) => {
    downloadByBase64(base64, filename, mime, bom)
  })
}

/**
 * 将Base64编码的数据下载为文件。
 *
 * @param buf - 数据缓冲区
 * @param filename - 文件名
 * @param mime - 媒体类型
 * @param bom - 是否写入字节顺序标记
 * @since 1.0.0
 */
export const downloadByBase64 = (buf: string, filename: string, mime?: string, bom?: BlobPart) => {
  const base64Buf = dataURLtoBlob(buf)
  downloadByData(base64Buf, filename, mime, bom)
}

/**
 * 将二进制数据下载为文件。
 *
 * @param data - 当前数据项
 * @param filename - 文件名
 * @param mime - 媒体类型
 * @param bom - 是否写入字节顺序标记
 * @since 1.0.0
 */
export const downloadByData = (data: BlobPart, filename: string, mime?: string, bom?: BlobPart) => {
  const blobData = typeof bom !== 'undefined' ? [bom, data] : [data]
  const blob = new Blob(blobData, { type: mime || 'application/octet-stream' })

  const blobURL = window.URL.createObjectURL(blob)
  const tempLink = document.createElement('a')
  tempLink.style.display = 'none'
  tempLink.href = blobURL
  tempLink.setAttribute('download', filename)
  if (typeof tempLink.download === 'undefined') {
    tempLink.setAttribute('target', '_blank')
  }
  document.body.appendChild(tempLink)
  tempLink.click()
  document.body.removeChild(tempLink)
  window.URL.revokeObjectURL(blobURL)
}

/**
 * 从指定地址下载文件。
 *
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const downloadByUrl = ({
  url,
  target = '_blank',
  fileName
}: {
  /**
   * 访问地址。
   *
   * @since 1.0.0
   */
  url: string
  /**
   * 目标对象。
   *
   * @since 1.0.0
   */
  target?: '_self' | '_blank'
  /**
   * 文件名。
   *
   * @since 1.0.0
   */
  fileName?: string
}): boolean => {
  const isChrome = window.navigator.userAgent.toLowerCase().indexOf('chrome') > -1
  const isSafari = window.navigator.userAgent.toLowerCase().indexOf('safari') > -1

  if (/(iP)/g.test(window.navigator.userAgent)) {
    console.error('Your browser does not support download!')
    return false
  }
  if (isChrome || isSafari) {
    const link = document.createElement('a')
    link.href = url
    link.target = target

    if (link.download !== undefined) {
      link.download = fileName || url.substring(url.lastIndexOf('/') + 1, url.length)
    }

    if (document.createEvent) {
      const e = document.createEvent('MouseEvents')
      e.initEvent('click', true, true)
      link.dispatchEvent(e)
      return true
    }
  }
  if (url.indexOf('?') === -1) {
    url += '?download'
  }

  openWindow(url, { target })
  return true
}

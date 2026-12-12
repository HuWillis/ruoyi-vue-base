import CryptoJS from 'crypto-js'
/**
 * 使用AES加密待发送的内容。
 *
 * @keyWord String  服务器随机返回的关键字
 * @param word - 待处理文本
 * @param keyWord - 键Word
 * @returns 使用AES加密待发送的内容的结果
 * @since 1.0.0
 */
export function aesEncrypt(word, keyWord = 'XwKsGlMcdPMEhR1B') {
  const key = CryptoJS.enc.Utf8.parse(keyWord)
  const srcs = CryptoJS.enc.Utf8.parse(word)
  const encrypted = CryptoJS.AES.encrypt(srcs, key, {
    mode: CryptoJS.mode.ECB,
    padding: CryptoJS.pad.Pkcs7
  })
  return encrypted.toString()
}

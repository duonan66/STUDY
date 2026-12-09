const phoneReg = /^1[3-9]\d{9}$/
const emailReg = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
const usernameReg = /^[a-zA-Z0-9_]{4,20}$/

export function isValidPhone(value) {
  return phoneReg.test(value)
}

export function isValidEmail(value) {
  return emailReg.test(value)
}

export function isValidUsername(value) {
  return usernameReg.test(value)
}

export function phoneValidator(rule, value, callback) {
  if (value && !isValidPhone(value)) {
    callback(new Error('手机号格式不正确'))
  } else {
    callback()
  }
}

export function emailValidator(rule, value, callback) {
  if (value && !isValidEmail(value)) {
    callback(new Error('邮箱格式不正确'))
  } else {
    callback()
  }
}

export function usernameValidator(rule, value, callback) {
  if (!value) {
    callback(new Error('请输入用户名'))
  } else if (!isValidUsername(value)) {
    callback(new Error('用户名需4-20位字母、数字或下划线'))
  } else {
    callback()
  }
}

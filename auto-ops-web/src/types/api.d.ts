export interface LoginRequest {
  username: string
  password: string
}

export interface UserInfoVO {
  id: number
  username: string
  nickname: string
  email: string
  phone: string
  avatar: string
  roles: string[]
  permissions: string[]
}

export interface LoginVO {
  token: string
  tokenType: string
  userInfo: UserInfoVO
}

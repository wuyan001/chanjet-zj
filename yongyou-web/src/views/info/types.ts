// 虽然字段很少 但是抽离出来 后续有扩展字段需求就很方便了

interface UserInfo {
  id: number;
  username: string;
  password: string;
  nickname: string;
  mobile: string;
  roles: string;
}

interface UserInline {
  formInline: UserInfo;
}
export type { UserInfo, UserInline };

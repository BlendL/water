import request from "@/utils/request";

// 生成代码（自定义路径）
export function genPlusCode(tableName) {
  return request({
    url: 'py/tool/gen/genCode/' + tableName,
    method: 'get'
  })
}

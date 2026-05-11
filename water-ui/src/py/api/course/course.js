import request from '@/utils/request';
let courseUrl = "/py/course";

// 分页查询课程信息列表
export function listCourse(query) {
  return request({
    url: courseUrl + '/list',
    method: 'get',
    params: query
  })
}

// 不分页查询课程信息列表
export function getCourseList(query) {
  return request({
    url: courseUrl + '/getList',
    method: 'get',
    params: query
  })
}

// 查询课程信息详细
export function getCourse(id) {
  return request({
    url: courseUrl + '/' +id,
    method: 'get'
  })
}

// 新增课程信息
export function addCourse(data) {
  return request({
    url: courseUrl,
    method: 'post',
    data: data
  })
}

// 修改课程信息
export function updateCourse(data) {
  return request({
    url: courseUrl,
    method: 'put',
    data: data
  })
}

// 删除课程信息
export function delCourse(ids) {
  return request({
    url: courseUrl + '/' + ids,
    method: 'delete'
  })
}
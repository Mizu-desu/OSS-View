package cn.edu.zjut.oss.userservice.mapper;

import cn.edu.zjut.oss.userservice.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper 接口
 * 
 * 继承 MyBatis-Plus 的 BaseMapper，提供基础的 CRUD 操作
 * 自定义方法使用 QueryWrapper 或 LambdaQueryWrapper 实现
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // BaseMapper 已提供以下基础方法：
    // - insert(T entity): 插入一条记录
    // - deleteById(Serializable id): 根据ID删除
    // - updateById(T entity): 根据ID更新
    // - selectById(Serializable id): 根据ID查询
    // - selectList(Wrapper<T> queryWrapper): 条件查询列表
    // - selectOne(Wrapper<T> queryWrapper): 条件查询单条
    // - selectCount(Wrapper<T> queryWrapper): 条件查询总数
    // - selectPage(Page<T> page, Wrapper<T> queryWrapper): 分页查询
    
    // 注意：JPA 的 findByXxx 方法需要改为使用 QueryWrapper 或 LambdaQueryWrapper
    // 例如：findByUsername(String username) 
    //      改为: selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username))
}

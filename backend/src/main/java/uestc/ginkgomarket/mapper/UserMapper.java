package uestc.ginkgomarket.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import uestc.ginkgomarket.entity.User;
import org.apache.ibatis.annotations.Mapper;
/**
 * 用户数据访问层
 * 只需要继承 BaseMapper<User>，一行方法都不用写
 * MyBatis-Plus 已经内置了 insert / deleteById / updateById / selectById / selectList 等十多个方法
 * @Mapper 告诉 MyBatis-Plus / Spring 这是一个 Mapper 接口，启动时用动态代理生成实现类
 */
@Mapper
public interface UserMapper extends BaseMapper<User>{

}

package uestc.ginkgomarket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import uestc.ginkgomarket.entity.Message;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {
}
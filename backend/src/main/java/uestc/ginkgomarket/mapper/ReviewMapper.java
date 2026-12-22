package uestc.ginkgomarket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import uestc.ginkgomarket.entity.Review;

/**
 * 评价数据访问层
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {
}

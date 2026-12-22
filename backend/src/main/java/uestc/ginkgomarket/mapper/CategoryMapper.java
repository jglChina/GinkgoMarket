package uestc.ginkgomarket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import uestc.ginkgomarket.entity.Category;

/**
 * 分类数据访问层
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
package uestc.ginkgomarket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import uestc.ginkgomarket.entity.Product;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
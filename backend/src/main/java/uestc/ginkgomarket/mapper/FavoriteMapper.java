package uestc.ginkgomarket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import uestc.ginkgomarket.entity.Favorite;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
}
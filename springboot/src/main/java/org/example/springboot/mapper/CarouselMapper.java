package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.Carousel;

/**
 * 轮播图数据访问接口
 * @author system
 */
@Mapper
public interface CarouselMapper extends BaseMapper<Carousel> {
}

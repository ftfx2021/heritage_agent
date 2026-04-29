package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.EcoDemoBase;

/**
 * 保护示范基地数据访问接口
 * @author system
 */
@Mapper
public interface EcoDemoBaseMapper extends BaseMapper<EcoDemoBase> {
}

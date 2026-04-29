package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.EcoProtectionArea;

/**
 * 国家级文化生态保护区数据访问接口
 * @author system
 */
@Mapper
public interface EcoProtectionAreaMapper extends BaseMapper<EcoProtectionArea> {
}

package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.RegistryType;

/**
 * 名册目录类型数据访问接口
 * @author system
 */
@Mapper
public interface RegistryTypeMapper extends BaseMapper<RegistryType> {
}

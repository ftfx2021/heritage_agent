package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.UnescoRegistry;

/**
 * 联合国教科文组织非遗名录数据访问接口
 * @author system
 */
@Mapper
public interface UnescoRegistryMapper extends BaseMapper<UnescoRegistry> {
}

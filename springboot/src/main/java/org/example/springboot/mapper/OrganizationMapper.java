package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.Organization;

/**
 * 机构数据访问接口
 * @author system
 */
@Mapper
public interface OrganizationMapper extends BaseMapper<Organization> {
}

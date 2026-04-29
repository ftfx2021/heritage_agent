package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.OrgCategory;

/**
 * 机构分类数据访问接口
 * @author system
 */
@Mapper
public interface OrgCategoryMapper extends BaseMapper<OrgCategory> {
}

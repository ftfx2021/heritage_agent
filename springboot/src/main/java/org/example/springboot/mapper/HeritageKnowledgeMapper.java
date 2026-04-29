package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.HeritageKnowledge;

/**
 * 非遗知识库Mapper接口
 */
@Mapper
public interface HeritageKnowledgeMapper extends BaseMapper<HeritageKnowledge> {
}

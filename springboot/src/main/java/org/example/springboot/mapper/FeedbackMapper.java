package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.Feedback;

/**
 * 用户反馈数据访问接口
 * @author system
 */
@Mapper
public interface FeedbackMapper extends BaseMapper<Feedback> {
}

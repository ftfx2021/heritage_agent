package org.example.springboot.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.FeedbackCreateDTO;
import org.example.springboot.dto.command.FeedbackReplyDTO;
import org.example.springboot.dto.response.FeedbackResponseDTO;
import org.example.springboot.entity.Feedback;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.exception.ServiceException;
import org.example.springboot.mapper.FeedbackMapper;
import org.example.springboot.service.convert.FeedbackConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户反馈服务
 * @author system
 */
@Slf4j
@Service
public class FeedbackService {

    @Resource
    private FeedbackMapper feedbackMapper;

    /**
     * 前台提交反馈
     */
    @Transactional(rollbackFor = Exception.class)
    public FeedbackResponseDTO createFeedback(FeedbackCreateDTO createDTO) {
        try {
            Feedback entity = FeedbackConvert.createCommandToEntity(createDTO);
            feedbackMapper.insert(entity);
            log.info("用户反馈提交成功: id={}", entity.getId());
            return FeedbackConvert.entityToResponse(entity);
        } catch (Exception e) {
            log.error("用户反馈提交失败", e);
            throw new ServiceException("反馈提交失败，请稍后重试");
        }
    }

    /**
     * 后台回复反馈
     */
    @Transactional(rollbackFor = Exception.class)
    public FeedbackResponseDTO replyFeedback(Long id, FeedbackReplyDTO replyDTO) {
        try {
            Feedback entity = feedbackMapper.selectById(id);
            if (entity == null) {
                throw new BusinessException("反馈不存在");
            }
            entity.setReply(replyDTO.getReply());
            entity.setStatus(1);
            feedbackMapper.updateById(entity);
            log.info("反馈回复成功: id={}", id);
            return FeedbackConvert.entityToResponse(entity);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("反馈回复失败: id={}", id, e);
            throw new ServiceException("反馈回复失败，请稍后重试");
        }
    }

    /**
     * 删除反馈
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteFeedback(Long id) {
        Feedback entity = feedbackMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("反馈不存在");
        }
        feedbackMapper.deleteById(id);
        log.info("反馈删除成功: id={}", id);
    }

    /**
     * 分页查询反馈
     */
    public Page<FeedbackResponseDTO> getFeedbackPage(Long current, Long size, String name, Integer status) {
        try {
            Page<Feedback> page = new Page<>(current, size);
            LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
            if (StrUtil.isNotBlank(name)) {
                wrapper.like(Feedback::getName, name);
            }
            if (status != null) {
                wrapper.eq(Feedback::getStatus, status);
            }
            wrapper.orderByDesc(Feedback::getCreateTime);

            Page<Feedback> entityPage = feedbackMapper.selectPage(page, wrapper);
            List<FeedbackResponseDTO> list = entityPage.getRecords().stream()
                    .map(FeedbackConvert::entityToResponse)
                    .collect(Collectors.toList());

            Page<FeedbackResponseDTO> responsePage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
            responsePage.setRecords(list);
            return responsePage;
        } catch (Exception e) {
            log.error("分页查询反馈失败", e);
            throw new ServiceException("分页查询反馈失败，请稍后重试");
        }
    }
}

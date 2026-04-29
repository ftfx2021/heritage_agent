package org.example.springboot.service.convert;

import org.example.springboot.dto.command.FeedbackCreateDTO;
import org.example.springboot.dto.response.FeedbackResponseDTO;
import org.example.springboot.entity.Feedback;

/**
 * 用户反馈DTO转换工具类
 * @author system
 */
public class FeedbackConvert {

    public static Feedback createCommandToEntity(FeedbackCreateDTO dto) {
        return Feedback.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .content(dto.getContent())
                .status(0)
                .build();
    }

    public static FeedbackResponseDTO entityToResponse(Feedback entity) {
        FeedbackResponseDTO dto = new FeedbackResponseDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setEmail(entity.getEmail());
        dto.setContent(entity.getContent());
        dto.setStatus(entity.getStatus());
        dto.setReply(entity.getReply());
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());
        return dto;
    }
}

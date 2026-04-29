package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.FeedbackCreateDTO;
import org.example.springboot.dto.command.FeedbackReplyDTO;
import org.example.springboot.dto.response.FeedbackResponseDTO;
import org.example.springboot.service.FeedbackService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 用户反馈管理控制器
 * @author system
 */
@Tag(name = "用户反馈管理", description = "用户反馈的提交、查询、回复操作")
@RequestMapping("/feedback")
@RestController
@Slf4j
@Validated
public class FeedbackController {

    @Resource
    private FeedbackService feedbackService;

    @Operation(summary = "提交反馈", description = "前台用户提交反馈留言（需验证码）")
    @PostMapping("/submit")
    public Result<FeedbackResponseDTO> submitFeedback(
            @Valid @RequestBody FeedbackCreateDTO createDTO) {
        log.info("用户提交反馈: name={}", createDTO.getName());
        FeedbackResponseDTO response = feedbackService.createFeedback(createDTO);
        return Result.success(response);
    }

    @Operation(summary = "分页查询反馈", description = "后台管理使用")
    @GetMapping("/page")
    public Result<Page<FeedbackResponseDTO>> getFeedbackPage(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "姓名关键词") @RequestParam(required = false) String name,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<FeedbackResponseDTO> response = feedbackService.getFeedbackPage(current, size, name, status);
        return Result.success(response);
    }

    @Operation(summary = "回复反馈", description = "后台管理回复用户反馈")
    @PutMapping("/{id}/reply")
    public Result<FeedbackResponseDTO> replyFeedback(
            @Parameter(description = "反馈ID") @PathVariable Long id,
            @Valid @RequestBody FeedbackReplyDTO replyDTO) {
        log.info("回复反馈: id={}", id);
        FeedbackResponseDTO response = feedbackService.replyFeedback(id, replyDTO);
        return Result.success(response);
    }

    @Operation(summary = "删除反馈")
    @DeleteMapping("/{id}")
    public Result<Void> deleteFeedback(
            @Parameter(description = "反馈ID") @PathVariable Long id) {
        log.info("删除反馈: id={}", id);
        feedbackService.deleteFeedback(id);
        return Result.success();
    }
}

package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.FriendlyLinkCreateDTO;
import org.example.springboot.dto.command.FriendlyLinkUpdateDTO;
import org.example.springboot.dto.response.FriendlyLinkResponseDTO;
import org.example.springboot.service.FriendlyLinkService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 友情链接管理控制器
 * @author system
 */
@Tag(name = "友情链接管理", description = "友情链接的增删改查操作")
@RequestMapping("/friendly-link")
@RestController
@Slf4j
@Validated
public class FriendlyLinkController {

    @Resource
    private FriendlyLinkService friendlyLinkService;

    @Operation(summary = "创建友情链接")
    @PostMapping("/create")
    public Result<FriendlyLinkResponseDTO> createFriendlyLink(
            @Valid @RequestBody FriendlyLinkCreateDTO createDTO) {
        log.info("创建友情链接请求: name={}", createDTO.getName());
        FriendlyLinkResponseDTO response = friendlyLinkService.createFriendlyLink(createDTO);
        return Result.success(response);
    }

    @Operation(summary = "获取友情链接详情")
    @GetMapping("/{id}")
    public Result<FriendlyLinkResponseDTO> getFriendlyLinkById(
            @Parameter(description = "友链ID") @PathVariable Long id) {
        FriendlyLinkResponseDTO response = friendlyLinkService.getFriendlyLinkById(id);
        return Result.success(response);
    }

    @Operation(summary = "分页查询友情链接")
    @GetMapping("/page")
    public Result<Page<FriendlyLinkResponseDTO>> getFriendlyLinkPage(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "名称关键词") @RequestParam(required = false) String name,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<FriendlyLinkResponseDTO> response = friendlyLinkService.getFriendlyLinkPage(current, size, name, status);
        return Result.success(response);
    }

    @Operation(summary = "更新友情链接")
    @PutMapping("/{id}")
    public Result<FriendlyLinkResponseDTO> updateFriendlyLink(
            @Parameter(description = "友链ID") @PathVariable Long id,
            @Valid @RequestBody FriendlyLinkUpdateDTO updateDTO) {
        log.info("更新友情链接请求: id={}", id);
        FriendlyLinkResponseDTO response = friendlyLinkService.updateFriendlyLink(id, updateDTO);
        return Result.success(response);
    }

    @Operation(summary = "删除友情链接")
    @DeleteMapping("/{id}")
    public Result<Void> deleteFriendlyLink(
            @Parameter(description = "友链ID") @PathVariable Long id) {
        log.info("删除友情链接请求: id={}", id);
        friendlyLinkService.deleteFriendlyLink(id);
        return Result.success();
    }

    @Operation(summary = "获取启用的友情链接列表", description = "前台首页使用，获取所有启用状态的友情链接")
    @GetMapping("/active")
    public Result<List<FriendlyLinkResponseDTO>> getActiveFriendlyLinks() {
        List<FriendlyLinkResponseDTO> response = friendlyLinkService.getActiveFriendlyLinks();
        return Result.success(response);
    }
}

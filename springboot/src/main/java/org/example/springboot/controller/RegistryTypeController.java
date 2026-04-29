package org.example.springboot.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.RegistryTypeCreateDTO;
import org.example.springboot.dto.command.RegistryTypeUpdateDTO;
import org.example.springboot.dto.response.RegistryTypeResponseDTO;
import org.example.springboot.service.RegistryTypeService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 名册目录类型管理控制器
 * @author system
 */
@Tag(name = "名册目录类型管理", description = "名册目录类型的增删改查操作")
@RequestMapping("/registry-type")
@RestController
@Slf4j
@Validated
public class RegistryTypeController {

    @Resource
    private RegistryTypeService registryTypeService;

    @Operation(summary = "获取所有类型列表")
    @GetMapping("/list")
    public Result<List<RegistryTypeResponseDTO>> getAllTypes() {
        return Result.success(registryTypeService.getAllTypes());
    }

    @Operation(summary = "获取所有启用的类型列表", description = "前台使用")
    @GetMapping("/list/enabled")
    public Result<List<RegistryTypeResponseDTO>> getEnabledTypes() {
        return Result.success(registryTypeService.getEnabledTypes());
    }

    @Operation(summary = "创建类型")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody RegistryTypeCreateDTO dto) {
        registryTypeService.create(dto);
        return Result.success();
    }

    @Operation(summary = "更新类型")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody RegistryTypeUpdateDTO dto) {
        registryTypeService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除类型")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "类型ID") @PathVariable Long id) {
        registryTypeService.delete(id);
        return Result.success();
    }

    @Operation(summary = "更新类型状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "类型ID") @PathVariable Long id,
            @Parameter(description = "状态 0禁用 1启用") @RequestParam Integer status) {
        registryTypeService.updateStatus(id, status);
        return Result.success();
    }
}

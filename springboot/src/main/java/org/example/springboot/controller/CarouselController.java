package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.CarouselCreateCommandDTO;
import org.example.springboot.dto.command.CarouselUpdateCommandDTO;
import org.example.springboot.dto.response.CarouselResponseDTO;
import org.example.springboot.service.CarouselService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 轮播图管理控制器
 * @author system
 */
@Tag(name = "轮播图管理", description = "轮播图的增删改查操作")
@RequestMapping("/carousel")
@RestController
@Slf4j
@Validated
public class CarouselController {

    @Resource
    private CarouselService carouselService;

    @Operation(summary = "创建轮播图")
    @PostMapping("/create")
    public Result<CarouselResponseDTO> createCarousel(
            @Valid @RequestBody CarouselCreateCommandDTO createDTO) {
        log.info("创建轮播图请求: mediaType={}", createDTO.getMediaType());
        CarouselResponseDTO response = carouselService.createCarousel(createDTO);
        return Result.success(response);
    }

    @Operation(summary = "获取轮播图详情")
    @GetMapping("/{id}")
    public Result<CarouselResponseDTO> getCarouselById(
            @Parameter(description = "轮播图ID") @PathVariable Long id) {
        CarouselResponseDTO response = carouselService.getCarouselById(id);
        return Result.success(response);
    }

    @Operation(summary = "分页查询轮播图")
    @GetMapping("/page")
    public Result<Page<CarouselResponseDTO>> getCarouselPage(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "标题关键词") @RequestParam(required = false) String title,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<CarouselResponseDTO> response = carouselService.getCarouselPage(current, size, title, status);
        return Result.success(response);
    }

    @Operation(summary = "更新轮播图")
    @PutMapping("/{id}")
    public Result<CarouselResponseDTO> updateCarousel(
            @Parameter(description = "轮播图ID") @PathVariable Long id,
            @Valid @RequestBody CarouselUpdateCommandDTO updateDTO) {
        log.info("更新轮播图请求: id={}", id);
        CarouselResponseDTO response = carouselService.updateCarousel(id, updateDTO);
        return Result.success(response);
    }

    @Operation(summary = "删除轮播图")
    @DeleteMapping("/{id}")
    public Result<Void> deleteCarousel(
            @Parameter(description = "轮播图ID") @PathVariable Long id) {
        log.info("删除轮播图请求: id={}", id);
        carouselService.deleteCarousel(id);
        return Result.success();
    }

    @Operation(summary = "获取启用的轮播图列表", description = "前台首页使用，获取所有启用状态的轮播图")
    @GetMapping("/active")
    public Result<List<CarouselResponseDTO>> getActiveCarousels() {
        List<CarouselResponseDTO> response = carouselService.getActiveCarousels();
        return Result.success(response);
    }
}

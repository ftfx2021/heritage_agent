package org.example.springboot.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.CarouselCreateCommandDTO;
import org.example.springboot.dto.command.CarouselUpdateCommandDTO;
import org.example.springboot.dto.response.CarouselResponseDTO;
import org.example.springboot.entity.Carousel;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.exception.ServiceException;
import org.example.springboot.mapper.CarouselMapper;
import org.example.springboot.service.convert.CarouselConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 轮播图服务
 * @author system
 */
@Slf4j
@Service
public class CarouselService {

    @Resource
    private CarouselMapper carouselMapper;

    /**
     * 创建轮播图
     */
    @Transactional(rollbackFor = Exception.class)
    public CarouselResponseDTO createCarousel(CarouselCreateCommandDTO createDTO) {
        try {
            Carousel carousel = CarouselConvert.createCommandToEntity(createDTO);
            carouselMapper.insert(carousel);
            log.info("轮播图创建成功: id={}", carousel.getId());
            return CarouselConvert.entityToResponse(carousel);
        } catch (Exception e) {
            log.error("轮播图创建失败", e);
            throw new ServiceException("轮播图创建失败，请稍后重试");
        }
    }

    /**
     * 根据ID获取轮播图
     */
    public CarouselResponseDTO getCarouselById(Long id) {
        Carousel carousel = carouselMapper.selectById(id);
        if (carousel == null) {
            throw new BusinessException("轮播图不存在");
        }
        return CarouselConvert.entityToResponse(carousel);
    }

    /**
     * 更新轮播图
     */
    @Transactional(rollbackFor = Exception.class)
    public CarouselResponseDTO updateCarousel(Long id, CarouselUpdateCommandDTO updateDTO) {
        try {
            Carousel carousel = carouselMapper.selectById(id);
            if (carousel == null) {
                throw new BusinessException("轮播图不存在");
            }
            CarouselConvert.applyUpdateToEntity(carousel, updateDTO);
            carouselMapper.updateById(carousel);
            log.info("轮播图更新成功: id={}", id);
            return CarouselConvert.entityToResponse(carousel);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("轮播图更新失败: id={}", id, e);
            throw new ServiceException("轮播图更新失败，请稍后重试");
        }
    }

    /**
     * 删除轮播图
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteCarousel(Long id) {
        Carousel carousel = carouselMapper.selectById(id);
        if (carousel == null) {
            throw new BusinessException("轮播图不存在");
        }
        carouselMapper.deleteById(id);
        log.info("轮播图删除成功: id={}", id);
    }

    /**
     * 分页查询轮播图
     */
    public Page<CarouselResponseDTO> getCarouselPage(Long current, Long size, String title, Integer status) {
        try {
            Page<Carousel> page = new Page<>(current, size);
            LambdaQueryWrapper<Carousel> wrapper = new LambdaQueryWrapper<>();
            if (StrUtil.isNotBlank(title)) {
                wrapper.like(Carousel::getTitle, title);
            }
            if (status != null) {
                wrapper.eq(Carousel::getStatus, status);
            }
            wrapper.orderByAsc(Carousel::getSortOrder).orderByDesc(Carousel::getCreateTime);

            Page<Carousel> carouselPage = carouselMapper.selectPage(page, wrapper);
            List<CarouselResponseDTO> list = carouselPage.getRecords().stream()
                    .map(CarouselConvert::entityToResponse)
                    .collect(Collectors.toList());

            Page<CarouselResponseDTO> responsePage = new Page<>(carouselPage.getCurrent(), carouselPage.getSize(), carouselPage.getTotal());
            responsePage.setRecords(list);
            return responsePage;
        } catch (Exception e) {
            log.error("分页查询轮播图失败", e);
            throw new ServiceException("分页查询轮播图失败，请稍后重试");
        }
    }

    /**
     * 获取启用的轮播图列表（前台首页使用）
     */
    public List<CarouselResponseDTO> getActiveCarousels() {
        try {
            LambdaQueryWrapper<Carousel> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Carousel::getStatus, 1)
                    .orderByAsc(Carousel::getSortOrder);
            List<Carousel> list = carouselMapper.selectList(wrapper);
            return list.stream()
                    .map(CarouselConvert::entityToResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取启用轮播图列表失败", e);
            throw new ServiceException("获取轮播图列表失败，请稍后重试");
        }
    }
}

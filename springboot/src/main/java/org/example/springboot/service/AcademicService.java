package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.AcademicCreateDTO;
import org.example.springboot.dto.command.AcademicUpdateDTO;
import org.example.springboot.dto.response.AcademicResponseDTO;
import org.example.springboot.entity.Academic;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.AcademicMapper;
import org.example.springboot.service.convert.AcademicConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 学术服务类
 * @author system
 */
@Slf4j
@Service
public class AcademicService extends ServiceImpl<AcademicMapper, Academic> {

    /**
     * 后台分页查询
     */
    public Page<AcademicResponseDTO> getAcademicPage(Long current, Long size, String keyword,
            Integer category, Integer status) {
        Page<Academic> page = new Page<>(current, size);
        LambdaQueryWrapper<Academic> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(Academic::getTitle, keyword.trim());
        }
        if (category != null) wrapper.eq(Academic::getCategory, category);
        if (status != null) wrapper.eq(Academic::getStatus, status);
        wrapper.orderByDesc(Academic::getCreateTime);

        Page<Academic> academicPage = page(page, wrapper);
        List<AcademicResponseDTO> dtoList = AcademicConvert.toResponseDTOList(academicPage.getRecords());

        Page<AcademicResponseDTO> result = new Page<>();
        result.setCurrent(academicPage.getCurrent());
        result.setSize(academicPage.getSize());
        result.setTotal(academicPage.getTotal());
        result.setRecords(dtoList);
        return result;
    }

    /**
     * 前台：按类别分页查询
     */
    public Page<AcademicResponseDTO> getAcademicByCategoryPage(Long current, Long size, Integer category) {
        Page<Academic> page = new Page<>(current, size);
        LambdaQueryWrapper<Academic> wrapper = new LambdaQueryWrapper<Academic>()
                .eq(Academic::getStatus, 1);
        if (category != null) wrapper.eq(Academic::getCategory, category);
        wrapper.orderByDesc(Academic::getCreateTime);

        Page<Academic> academicPage = page(page, wrapper);
        List<AcademicResponseDTO> dtoList = AcademicConvert.toResponseDTOList(academicPage.getRecords());

        Page<AcademicResponseDTO> result = new Page<>();
        result.setCurrent(academicPage.getCurrent());
        result.setSize(academicPage.getSize());
        result.setTotal(academicPage.getTotal());
        result.setRecords(dtoList);
        return result;
    }

    public AcademicResponseDTO getAcademicById(Long id) {
        Academic academic = getById(id);
        if (academic == null) throw new BusinessException("学术内容不存在");
        return AcademicConvert.toResponseDTO(academic);
    }

    @Transactional(rollbackFor = Exception.class)
    public void createAcademic(AcademicCreateDTO dto) {
        Academic academic = AcademicConvert.toEntity(dto);
        save(academic);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateAcademic(AcademicUpdateDTO dto) {
        Academic existing = getById(dto.getId());
        if (existing == null) throw new BusinessException("学术内容不存在");
        Academic academic = AcademicConvert.toEntity(dto);
        updateById(academic);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteAcademic(Long id) {
        Academic academic = getById(id);
        if (academic == null) throw new BusinessException("学术内容不存在");
        removeById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        Academic academic = getById(id);
        if (academic == null) throw new BusinessException("学术内容不存在");
        academic.setStatus(status);
        updateById(academic);
    }
}

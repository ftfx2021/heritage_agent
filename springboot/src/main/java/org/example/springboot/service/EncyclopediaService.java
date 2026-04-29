package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.EncyclopediaCreateDTO;
import org.example.springboot.dto.command.EncyclopediaUpdateDTO;
import org.example.springboot.dto.response.EncyclopediaResponseDTO;
import org.example.springboot.entity.Encyclopedia;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.EncyclopediaMapper;
import org.example.springboot.service.convert.EncyclopediaConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 百科服务类
 * @author system
 */
@Slf4j
@Service
public class EncyclopediaService extends ServiceImpl<EncyclopediaMapper, Encyclopedia> {

    /**
     * 后台分页查询
     */
    public Page<EncyclopediaResponseDTO> getEncyclopediaPage(Long current, Long size, String keyword,
            Integer type, Integer subType, Integer status) {
        Page<Encyclopedia> page = new Page<>(current, size);
        LambdaQueryWrapper<Encyclopedia> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(Encyclopedia::getTitle, keyword.trim());
        }
        if (type != null) wrapper.eq(Encyclopedia::getType, type);
        if (subType != null) wrapper.eq(Encyclopedia::getSubType, subType);
        if (status != null) wrapper.eq(Encyclopedia::getStatus, status);
        wrapper.orderByAsc(Encyclopedia::getSortOrder).orderByDesc(Encyclopedia::getCreateTime);

        Page<Encyclopedia> entityPage = page(page, wrapper);
        List<EncyclopediaResponseDTO> dtoList = EncyclopediaConvert.toResponseDTOList(entityPage.getRecords());

        Page<EncyclopediaResponseDTO> result = new Page<>();
        result.setCurrent(entityPage.getCurrent());
        result.setSize(entityPage.getSize());
        result.setTotal(entityPage.getTotal());
        result.setRecords(dtoList);
        return result;
    }

    /**
     * 前台：按类型和子类型查询列表
     */
    public List<EncyclopediaResponseDTO> getEncyclopediaByType(Integer type, Integer subType) {
        LambdaQueryWrapper<Encyclopedia> wrapper = new LambdaQueryWrapper<Encyclopedia>()
                .eq(Encyclopedia::getStatus, 1)
                .eq(Encyclopedia::getType, type);
        if (subType != null) wrapper.eq(Encyclopedia::getSubType, subType);
        wrapper.orderByAsc(Encyclopedia::getSortOrder).orderByDesc(Encyclopedia::getCreateTime);

        List<Encyclopedia> entities = list(wrapper);
        return EncyclopediaConvert.toResponseDTOList(entities);
    }

    public EncyclopediaResponseDTO getEncyclopediaById(Long id) {
        Encyclopedia entity = getById(id);
        if (entity == null) throw new BusinessException("百科内容不存在");
        return EncyclopediaConvert.toResponseDTO(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void createEncyclopedia(EncyclopediaCreateDTO dto) {
        Encyclopedia entity = EncyclopediaConvert.toEntity(dto);
        save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateEncyclopedia(EncyclopediaUpdateDTO dto) {
        Encyclopedia existing = getById(dto.getId());
        if (existing == null) throw new BusinessException("百科内容不存在");
        Encyclopedia entity = EncyclopediaConvert.toEntity(dto);
        updateById(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteEncyclopedia(Long id) {
        Encyclopedia entity = getById(id);
        if (entity == null) throw new BusinessException("百科内容不存在");
        removeById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        Encyclopedia entity = getById(id);
        if (entity == null) throw new BusinessException("百科内容不存在");
        entity.setStatus(status);
        updateById(entity);
    }
}

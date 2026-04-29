package org.example.springboot.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.FriendlyLinkCreateDTO;
import org.example.springboot.dto.command.FriendlyLinkUpdateDTO;
import org.example.springboot.dto.response.FriendlyLinkResponseDTO;
import org.example.springboot.entity.FriendlyLink;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.exception.ServiceException;
import org.example.springboot.mapper.FriendlyLinkMapper;
import org.example.springboot.service.convert.FriendlyLinkConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 友情链接服务
 * @author system
 */
@Slf4j
@Service
public class FriendlyLinkService {

    @Resource
    private FriendlyLinkMapper friendlyLinkMapper;

    /**
     * 创建友情链接
     */
    @Transactional(rollbackFor = Exception.class)
    public FriendlyLinkResponseDTO createFriendlyLink(FriendlyLinkCreateDTO createDTO) {
        try {
            FriendlyLink entity = FriendlyLinkConvert.createCommandToEntity(createDTO);
            friendlyLinkMapper.insert(entity);
            log.info("友情链接创建成功: id={}", entity.getId());
            return FriendlyLinkConvert.entityToResponse(entity);
        } catch (Exception e) {
            log.error("友情链接创建失败", e);
            throw new ServiceException("友情链接创建失败，请稍后重试");
        }
    }

    /**
     * 根据ID获取友情链接
     */
    public FriendlyLinkResponseDTO getFriendlyLinkById(Long id) {
        FriendlyLink entity = friendlyLinkMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("友情链接不存在");
        }
        return FriendlyLinkConvert.entityToResponse(entity);
    }

    /**
     * 更新友情链接
     */
    @Transactional(rollbackFor = Exception.class)
    public FriendlyLinkResponseDTO updateFriendlyLink(Long id, FriendlyLinkUpdateDTO updateDTO) {
        try {
            FriendlyLink entity = friendlyLinkMapper.selectById(id);
            if (entity == null) {
                throw new BusinessException("友情链接不存在");
            }
            FriendlyLinkConvert.applyUpdateToEntity(entity, updateDTO);
            friendlyLinkMapper.updateById(entity);
            log.info("友情链接更新成功: id={}", id);
            return FriendlyLinkConvert.entityToResponse(entity);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("友情链接更新失败: id={}", id, e);
            throw new ServiceException("友情链接更新失败，请稍后重试");
        }
    }

    /**
     * 删除友情链接
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteFriendlyLink(Long id) {
        FriendlyLink entity = friendlyLinkMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("友情链接不存在");
        }
        friendlyLinkMapper.deleteById(id);
        log.info("友情链接删除成功: id={}", id);
    }

    /**
     * 分页查询友情链接
     */
    public Page<FriendlyLinkResponseDTO> getFriendlyLinkPage(Long current, Long size, String name, Integer status) {
        try {
            Page<FriendlyLink> page = new Page<>(current, size);
            LambdaQueryWrapper<FriendlyLink> wrapper = new LambdaQueryWrapper<>();
            if (StrUtil.isNotBlank(name)) {
                wrapper.like(FriendlyLink::getName, name);
            }
            if (status != null) {
                wrapper.eq(FriendlyLink::getStatus, status);
            }
            wrapper.orderByAsc(FriendlyLink::getSortOrder).orderByDesc(FriendlyLink::getCreateTime);

            Page<FriendlyLink> entityPage = friendlyLinkMapper.selectPage(page, wrapper);
            List<FriendlyLinkResponseDTO> list = entityPage.getRecords().stream()
                    .map(FriendlyLinkConvert::entityToResponse)
                    .collect(Collectors.toList());

            Page<FriendlyLinkResponseDTO> responsePage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
            responsePage.setRecords(list);
            return responsePage;
        } catch (Exception e) {
            log.error("分页查询友情链接失败", e);
            throw new ServiceException("分页查询友情链接失败，请稍后重试");
        }
    }

    /**
     * 获取启用的友情链接列表（前台使用）
     */
    public List<FriendlyLinkResponseDTO> getActiveFriendlyLinks() {
        try {
            LambdaQueryWrapper<FriendlyLink> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(FriendlyLink::getStatus, 1)
                    .orderByAsc(FriendlyLink::getSortOrder);
            List<FriendlyLink> list = friendlyLinkMapper.selectList(wrapper);
            return list.stream()
                    .map(FriendlyLinkConvert::entityToResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取启用友情链接列表失败", e);
            throw new ServiceException("获取友情链接列表失败，请稍后重试");
        }
    }
}

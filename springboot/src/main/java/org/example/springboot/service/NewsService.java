package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.NewsCreateDTO;
import org.example.springboot.dto.command.NewsUpdateDTO;
import org.example.springboot.dto.response.NewsResponseDTO;
import org.example.springboot.entity.News;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.NewsMapper;
import org.example.springboot.service.convert.NewsConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 资讯服务类
 * @author system
 */
@Slf4j
@Service
public class NewsService extends ServiceImpl<NewsMapper, News> {

    /**
     * 后台分页查询
     */
    public Page<NewsResponseDTO> getNewsPage(Long current, Long size, String keyword,
            Integer category, Integer subCategory, Integer isFeatured, Integer status) {
        Page<News> page = new Page<>(current, size);
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(News::getTitle, keyword.trim());
        }
        if (category != null) wrapper.eq(News::getCategory, category);
        if (subCategory != null) wrapper.eq(News::getSubCategory, subCategory);
        if (isFeatured != null) wrapper.eq(News::getIsFeatured, isFeatured);
        if (status != null) wrapper.eq(News::getStatus, status);
        wrapper.orderByDesc(News::getCreateTime);

        Page<News> newsPage = page(page, wrapper);
        List<NewsResponseDTO> dtoList = NewsConvert.toResponseDTOList(newsPage.getRecords());

        Page<NewsResponseDTO> result = new Page<>();
        result.setCurrent(newsPage.getCurrent());
        result.setSize(newsPage.getSize());
        result.setTotal(newsPage.getTotal());
        result.setRecords(dtoList);
        return result;
    }

    /**
     * 前台：获取推介资讯列表
     */
    public List<NewsResponseDTO> getFeaturedNews(Integer limit) {
        List<News> list = list(new LambdaQueryWrapper<News>()
                .eq(News::getStatus, 1)
                .eq(News::getIsFeatured, 1)
                .eq(News::getCategory, 1) // 仅新闻动态
                .orderByDesc(News::getCreateTime)
                .last(limit != null ? "LIMIT " + limit : "LIMIT 6"));
        return NewsConvert.toResponseDTOList(list);
    }

    /**
     * 前台：按大类分页查询
     */
    public Page<NewsResponseDTO> getNewsByCategoryPage(Long current, Long size,
            Integer category, Integer subCategory) {
        Page<News> page = new Page<>(current, size);
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<News>()
                .eq(News::getStatus, 1);
        if (category != null) wrapper.eq(News::getCategory, category);
        if (subCategory != null) wrapper.eq(News::getSubCategory, subCategory);
        wrapper.orderByDesc(News::getCreateTime);

        Page<News> newsPage = page(page, wrapper);
        List<NewsResponseDTO> dtoList = NewsConvert.toResponseDTOList(newsPage.getRecords());

        Page<NewsResponseDTO> result = new Page<>();
        result.setCurrent(newsPage.getCurrent());
        result.setSize(newsPage.getSize());
        result.setTotal(newsPage.getTotal());
        result.setRecords(dtoList);
        return result;
    }

    /**
     * 前台：按大类获取最新N条
     */
    public List<NewsResponseDTO> getLatestByCategory(Integer category, Integer subCategory, Integer limit) {
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<News>()
                .eq(News::getStatus, 1);
        if (category != null) wrapper.eq(News::getCategory, category);
        if (subCategory != null) wrapper.eq(News::getSubCategory, subCategory);
        wrapper.orderByDesc(News::getCreateTime)
                .last("LIMIT " + (limit != null ? limit : 6));
        return NewsConvert.toResponseDTOList(list(wrapper));
    }

    public NewsResponseDTO getNewsById(Long id) {
        News news = getById(id);
        if (news == null) throw new BusinessException("资讯不存在");
        return NewsConvert.toResponseDTO(news);
    }

    @Transactional(rollbackFor = Exception.class)
    public void createNews(NewsCreateDTO dto) {
        News news = NewsConvert.toEntity(dto);
        save(news);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateNews(NewsUpdateDTO dto) {
        News existing = getById(dto.getId());
        if (existing == null) throw new BusinessException("资讯不存在");
        News news = NewsConvert.toEntity(dto);
        updateById(news);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteNews(Long id) {
        News news = getById(id);
        if (news == null) throw new BusinessException("资讯不存在");
        removeById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        News news = getById(id);
        if (news == null) throw new BusinessException("资讯不存在");
        news.setStatus(status);
        updateById(news);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateFeatured(Long id, Integer isFeatured) {
        News news = getById(id);
        if (news == null) throw new BusinessException("资讯不存在");
        news.setIsFeatured(isFeatured);
        updateById(news);
    }
}

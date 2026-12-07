package com.zc.search.controller;


import cn.hutool.core.util.StrUtil;
import com.hmall.common.domain.PageDTO;
import com.zc.item.domain.query.ItemPageQuery;
import com.zc.item.service.IItemService;
import com.zc.search.config.clientConfig;
import dto.ItemDTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

@Api(tags = "搜索相关接口")
@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
public class SearchController {

    private final IItemService itemService;
    private final RestHighLevelClient client;
    private final clientConfig clientConfig;

    @ApiOperation("搜索商品")
    @GetMapping("/list")
    public PageDTO<ItemDTO> search(ItemPageQuery query) throws IOException {
        // 分页查询
//        Page<Item> result = itemService.lambdaQuery()
//                .like(StrUtil.isNotBlank(query.getKey()), Item::getName, query.getKey())
//                .eq(StrUtil.isNotBlank(query.getBrand()), Item::getBrand, query.getBrand())
//                .eq(StrUtil.isNotBlank(query.getCategory()), Item::getCategory, query.getCategory())
//                .eq(Item::getStatus, 1)
//                .between(query.getMaxPrice() != null, Item::getPrice, query.getMinPrice(), query.getMaxPrice())
//                .page(query.toMpPage("update_time", false));

        int pageNo = query.getPageNo();
        int pageSize =query.getPageSize();

        SearchRequest searchRequest = new SearchRequest(clientConfig.getEsIndex());
        // 查询所有列表
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        if (StrUtil.isNotBlank(query.getKey())){
            boolQuery.must(QueryBuilders.matchQuery("name", query.getKey()));
        }

        // 分类查询
        if (StrUtil.isNotBlank(query.getCategory())){
            boolQuery.filter(QueryBuilders.termQuery("category", query.getCategory()));
        }

        // 品牌查询
        if (StrUtil.isNotBlank(query.getBrand())){
            boolQuery.filter(QueryBuilders.termQuery("brand", query.getBrand()));
        }

        // 价格范围
        RangeQueryBuilder rangeQuery = QueryBuilders.rangeQuery("price");
        if (query.getMinPrice() != null){
            rangeQuery.gte(query.getMinPrice());
        }
        if (query.getMaxPrice() != null){
            rangeQuery.lte(query.getMaxPrice());
        }
        boolQuery.filter(rangeQuery);

        searchRequest.source().query(boolQuery);
        SearchResponse searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);
        return clientConfig.handleResponse(searchResponse, ItemDTO.class, pageNo, pageSize);
    }
}

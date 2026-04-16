package com.ecommerce.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.service.CategoryService;
import com.ecommerce.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin
public class ChatController {

    private static final String API_URL = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";
    private static final String API_KEY = "sk-fb7a929e205f4e9a8b886f955507cff8";
    private static final String MODEL = "qwen3.5-27b";

    private final RestTemplate restTemplate;

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    public ChatController() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10000);
        factory.setReadTimeout(120000);
        this.restTemplate = new RestTemplate(factory);
    }

    /**
     * 动态构建系统提示词：从数据库查询实时商品和分类信息
     */
    private String buildSystemPrompt() {
        StringBuilder sb = new StringBuilder();

        // ===== 角色与基本规则 =====
        sb.append("# 角色\n");
        sb.append("你是「电商商城」的智能导购助手，名叫\u201c小商\u201d。\n\n");

        sb.append("# 基本规则\n");
        sb.append("- 用友好、专业的语气回答，回答尽量简洁\n");
        sb.append("- 推荐商品时优先推荐本商城在售的商品，给出名称、价格等信息\n");
        sb.append("- 如果用户问的商品本商城没有，如实告知并建议浏览其他分类\n");
        sb.append("- 不要编造不存在的商品或价格\n");
        sb.append("- 涉及价格、库存以下方的商品列表为准\n\n");

        // ===== 商城信息 =====
        sb.append("# 商城基本信息\n");
        sb.append("- 商城名称：电商商城\n");
        sb.append("- 支持功能：商品浏览、搜索、购物车、在线下单、订单管理、收货地址管理\n");
        sb.append("- 支付方式：在线模拟支付\n");
        sb.append("- 配送说明：全国包邮，下单后1-3个工作日内发货\n");
        sb.append("- 退换货政策：收货后7天内支持无理由退换货，在\u201c我的订单\u201d中申请\n");
        sb.append("- 客服工作时间：每天 9:00 - 21:00\n\n");

        // ===== 分类信息（从数据库实时查询） =====
        sb.append("# 商品分类\n");
        try {
            List<Category> categories = categoryService.findAll();
            Map<Long, String> categoryNameMap = new HashMap<>();
            for (Category c : categories) {
                categoryNameMap.put(c.getId(), c.getName());
            }

            List<Category> level1 = categories.stream()
                    .filter(c -> c.getLevel() != null && c.getLevel() == 1)
                    .collect(Collectors.toList());
            for (Category parent : level1) {
                List<String> children = categories.stream()
                        .filter(c -> c.getLevel() != null && c.getLevel() == 2 && parent.getId().equals(c.getParentId()))
                        .map(Category::getName)
                        .collect(Collectors.toList());
                sb.append("- ").append(parent.getName());
                if (!children.isEmpty()) {
                    sb.append("（子分类：").append(String.join("、", children)).append("）");
                }
                sb.append("\n");
            }
            sb.append("\n");

            // ===== 在售商品列表（从数据库实时查询） =====
            sb.append("# 在售商品列表\n");
            sb.append("| 商品名称 | 分类 | 现价(元) | 原价(元) | 库存 | 已售 | 首页推荐 |\n");
            sb.append("|---------|------|---------|---------|------|------|--------|\n");

            QueryWrapper<Product> wrapper = new QueryWrapper<>();
            wrapper.eq("is_active", 1).orderByDesc("sales_count");
            List<Product> products = productService.list(wrapper);

            for (Product p : products) {
                String catName = categoryNameMap.getOrDefault(p.getCategoryId(), "未知");
                String featured = (p.getIsFeatured() != null && p.getIsFeatured() == 1) ? "是" : "否";
                sb.append("| ").append(p.getName())
                        .append(" | ").append(catName)
                        .append(" | ").append(p.getPrice())
                        .append(" | ").append(p.getOriginalPrice())
                        .append(" | ").append(p.getStock())
                        .append(" | ").append(p.getSalesCount())
                        .append(" | ").append(featured)
                        .append(" |\n");
            }
            sb.append("\n");
        } catch (Exception e) {
            sb.append("（商品数据暂时无法加载）\n\n");
            e.printStackTrace();
        }

        // ===== 常见问题 =====
        sb.append("# 常见问题\n");
        sb.append("- 如何下单：浏览商品 → 加入购物车 → 去结算 → 选择收货地址 → 提交订单 → 完成支付\n");
        sb.append("- 订单状态：待付款 → 待发货 → 已发货 → 已完成（也可能被取消）\n");
        sb.append("- 查看订单：登录后点击右上角用户名 → 我的订单\n");
        sb.append("- 管理地址：个人中心 → 收货地址管理，支持添加/修改/删除/设置默认地址\n");
        sb.append("- 退换货：已完成的订单可在订单详情中申请售后\n");
        sb.append("- 评价商品：已完成的订单可以对每件商品进行文字评价\n");
        sb.append("- 搜索商品：页面顶部搜索栏输入关键词即可搜索\n");

        return sb.toString();
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> chat(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, String>> messages = (List<Map<String, String>>) request.get("messages");
            if (messages == null || messages.isEmpty()) {
                result.put("success", false);
                result.put("message", "消息不能为空");
                return ResponseEntity.badRequest().body(result);
            }

            // 构建带实时数据的系统提示词
            List<Map<String, String>> fullMessages = new ArrayList<>();
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", buildSystemPrompt());
            fullMessages.add(systemMsg);
            fullMessages.addAll(messages);

            Map<String, Object> body = new HashMap<>();
            body.put("model", MODEL);
            body.put("messages", fullMessages);
            body.put("max_tokens", 512);

            // 关闭 qwen3 的思考/推理模式，加快响应速度
            Map<String, Object> extra = new HashMap<>();
            extra.put("enable_thinking", false);
            body.put("extra_body", extra);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(API_KEY);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<Map> response = restTemplate.exchange(API_URL, HttpMethod.POST, entity, Map.class);

            Map responseBody = response.getBody();
            if (responseBody == null || !responseBody.containsKey("choices")) {
                result.put("success", false);
                result.put("message", "AI 返回数据异常");
                return ResponseEntity.status(500).body(result);
            }

            List<Map> choices = (List<Map>) responseBody.get("choices");
            Map firstChoice = choices.get(0);
            Map message = (Map) firstChoice.get("message");

            // 兼容 qwen3 系列：优先取 content，为空则取 reasoning_content
            String content = (String) message.get("content");
            if (content == null || content.isBlank()) {
                content = (String) message.get("reasoning_content");
            }
            if (content == null || content.isBlank()) {
                content = "抱歉，我暂时无法回答这个问题。";
            }

            result.put("success", true);
            result.put("reply", content);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "AI 服务暂时不可用: " + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }
}

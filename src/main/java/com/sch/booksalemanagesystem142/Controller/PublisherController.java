package com.sch.booksalemanagesystem142.Controller;

import com.sch.booksalemanagesystem142.Bean.Publisher;
import com.sch.booksalemanagesystem142.Service.PublisherService;
import com.sch.booksalemanagesystem142.Utils.ApiResponse;
import com.sch.booksalemanagesystem142.Utils.Preconditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * PublisherController - 出版社管理控制器
 *
 * 工业级特性：
 *  - 控制器只做 I/O 映射，不做业务逻辑
 *  - 统一响应格式 ApiResponse
 *  - 全局异常处理 + 参数校验
 *  - 使用 RESTful 风格
 */
@RestController
@RequestMapping("/api/publisher")
public class PublisherController {

    private static final Logger log = LoggerFactory.getLogger(PublisherController.class);

    @Autowired
    private PublisherService publisherService;

    /**
     * 查询所有出版社
     */
    @GetMapping("/list")
    public ApiResponse<List<Publisher>> listAll() {
        List<Publisher> publishers = publisherService.findAll();
        return ApiResponse.success(publishers);
    }

    /**
     * 根据 ID 查询出版社
     */
    @GetMapping("/{id}")
    public ApiResponse<Publisher> getById(@PathVariable("id") Integer id) {
        Preconditions.checkNotNull(id, "出版社 ID 不能为空");

        Publisher publisher = publisherService.findById(id);
        return ApiResponse.success(publisher);
    }

    /**
     * 创建出版社
     */
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody Publisher publisher) {

        Preconditions.checkNotNull(publisher, "出版社对象不能为空");
        Preconditions.checkNotBlank(publisher.getPublisherName(), "出版社名称不能为空");

        publisherService.insertPublisher(publisher);

        log.info("[PublisherController] 创建出版社 name={}", publisher.getPublisherName());
        return ApiResponse.success();
    }

    /**
     * 更新出版社信息
     */
    @PutMapping("/update")
    public ApiResponse<Void> update(@RequestBody Publisher publisher) {

        Preconditions.checkNotNull(publisher, "出版社对象不能为空");
        Preconditions.checkNotNull(publisher.getPublisherId(), "出版社 ID 不能为空");
        Preconditions.checkNotBlank(publisher.getPublisherName(), "出版社名称不能为空");

        publisherService.updatePublisher(publisher);

        log.info("[PublisherController] 更新出版社 id={}, name={}",
                publisher.getPublisherId(), publisher.getPublisherName());
        return ApiResponse.success();
    }

    /**
     * 删除出版社
     *
     * 若存在图书引用该 publisher，应该在 Service 中做保护，避免数据不一致。
     */
    @DeleteMapping("/delete/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Integer id) {
        Preconditions.checkNotNull(id, "出版社 ID 不能为空");

        publisherService.deletePublisher(id);

        log.info("[PublisherController] 删除出版社 id={}", id);
        return ApiResponse.success();
    }
}

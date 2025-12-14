package com.sch.booksalemanagesystem142.Service.Impl;

import com.sch.booksalemanagesystem142.Bean.Publisher;
import com.sch.booksalemanagesystem142.Mapper.PublisherMapper;
import com.sch.booksalemanagesystem142.Service.PublisherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(rollbackFor = Exception.class)
public class PublisherServiceImpl implements PublisherService {

    @Autowired
    private PublisherMapper publisherMapper;

    @Override
    public List<Publisher> findAll() {
        return publisherMapper.findAll();
    }

    @Override
    public Publisher findById(Integer id) {
        return publisherMapper.findById(id);
    }

    @Override
    public boolean insertPublisher(Publisher publisher) {
        return publisherMapper.insert(publisher) > 0;
    }

    @Override
    public boolean updatePublisher(Publisher publisher) {
        return publisherMapper.update(publisher) > 0;
    }

    @Override
    public boolean deletePublisher(Integer id) {
        return publisherMapper.delete(id) > 0;
    }
}

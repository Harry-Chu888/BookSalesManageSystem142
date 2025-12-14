package com.sch.booksalemanagesystem142.Service;

import com.sch.booksalemanagesystem142.Bean.Publisher;

import java.util.List;

public interface PublisherService {
    List<Publisher> findAll();
    Publisher findById(Integer id);
    boolean insertPublisher(Publisher publisher);
    boolean updatePublisher(Publisher publisher);
    boolean deletePublisher(Integer id);
}

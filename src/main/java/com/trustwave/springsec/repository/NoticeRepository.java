package com.trustwave.springsec.repository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import com.trustwave.springsec.entity.Notice;

@Repository
public interface NoticeRepository extends CrudRepository<Notice, Long> {

  @Query("from Notice where CURRENT_DATE between noticeBeginDt and noticeEndDt")
  List<Notice> findAllActiveNotices();
}

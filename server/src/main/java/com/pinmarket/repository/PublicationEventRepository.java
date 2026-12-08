package com.pinmarket.repository;
import com.pinmarket.domain.PublicationEvent; import org.springframework.data.jpa.repository.JpaRepository;
public interface PublicationEventRepository extends JpaRepository<PublicationEvent,String>{int countByProduct_Id(String productId);}

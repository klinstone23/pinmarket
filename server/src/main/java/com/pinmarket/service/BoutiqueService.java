package com.pinmarket.service;

import com.pinmarket.domain.User;
import com.pinmarket.dto.ApiDtos.*;
import com.pinmarket.repository.UserRepository;
import com.pinmarket.repository.SellerFollowRepository;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BoutiqueService {
    private final UserRepository users;
    private final ProductService products;
    private final DtoMapper mapper;
    private final SellerFollowRepository follows;

    public BoutiqueService(
        UserRepository users,
        ProductService products,
        DtoMapper mapper,
        SellerFollowRepository follows
    ) {
        this.users = users;
        this.products = products;
        this.mapper = mapper;
        this.follows = follows;
    }

    @Transactional(readOnly = true)
    public java.util.List<BoutiqueSummaryDto> list() {
        return users.findAllEnabledSellerProfiles().stream()
            .map(user -> new BoutiqueSummaryDto(
                user.getId(),
                user.getName(),
                mapper.seller(user.getSeller()),
                follows.countBySeller_Id(user.getId())
            ))
            .toList();
    }

    @Transactional(readOnly = true)
    public BoutiqueDto get(String sellerId, int page, int limit) {
        User user = users.findById(sellerId)
            .orElseThrow(() -> new NoSuchElementException("Boutique not found"));

        if (user.getSeller() == null) {
            throw new NoSuchElementException("Boutique not found");
        }

        PageDto<ProductDto> listing =
            products.browse(page, limit, null, null, false, sellerId);

        return new BoutiqueDto(
            user.getId(),
            user.getName(),
            mapper.seller(user.getSeller()),
            follows.countBySeller_Id(sellerId),
            listing
        );
    }
}

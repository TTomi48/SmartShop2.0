package hu.bme.backend.services;

import hu.bme.backend.entities.ShoppingItem;
import hu.bme.backend.dto.ShoppingListItemResponse;
import hu.bme.backend.exceptions.ResourceNotFoundException;
import hu.bme.backend.repositories.CategoryRepository;
import hu.bme.backend.repositories.ShoppingItemRepository;
import hu.bme.backend.services.records.ShoppingItemRequest;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ShoppingItemService {
    private final ShoppingItemRepository shoppingItemRepository;
    private final CategoryRepository categoryRepository;
    private final StoreService storeService;
    private final StoreCategoryService storeCategoryService;

    public List<ShoppingItem> getAllItems() {
        return shoppingItemRepository.findAll();
    }

    public ShoppingItem getItemById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id is null");
        }
        return shoppingItemRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Item with id " + id + " not found"));
    }

    @Transactional
    public ShoppingItem createItem(ShoppingItemRequest dto) {
        validateInputs(dto);

        var item = new ShoppingItem();
        saveItem(dto, item);
        return item;
    }

    public ShoppingItem updateItem(
            Long id,
            ShoppingItemRequest dto) {

        if (id == null) {
            throw new IllegalArgumentException("id is null");
        }

        validateInputs(dto);

        var item = getItemById(id);

        saveItem(dto, item);

        return item;
    }

    public void validateInputs(ShoppingItemRequest dto) {
        if (dto == null) {
            throw new IllegalArgumentException("createShoppingItemRequest is null");
        }

        if (dto.name() == null
                || dto.name().isBlank()
                || dto.categoryId() == null
        ) {
            throw new IllegalArgumentException("createShoppingItemRequest is null");
        }

        normalizeQuantity(dto.quantity());

        if (dto.note() != null && dto.note().length() > 250) {
            throw new IllegalArgumentException("createShoppingItemRequest is too long");
        }
    }

    public void saveItem(ShoppingItemRequest dto, ShoppingItem item) {
        var quantity = normalizeQuantity(dto.quantity());
        var category = categoryRepository.findById(dto.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category with id " + dto.categoryId() + " not found"));

        item.setProductName(dto.name());
        item.setCategory(category);
        item.setQty(quantity);
        item.setUnit(dto.unit());
        item.setComment(dto.note());
        shoppingItemRepository.save(item);
    }

    private BigDecimal normalizeQuantity(BigDecimal quantity) {
        if (quantity == null) return null;
        if (quantity.signum() <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        // A positive input can still round down to zero at the stored precision.
        var rounded = quantity.setScale(3, RoundingMode.HALF_UP);
        if (rounded.signum() <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 0.001 after rounding to three decimal places");
        }
        return rounded.stripTrailingZeros();
    }

    @Transactional
    public void deleteItem(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id is null");
        }
        var item = getItemById(id);
        shoppingItemRepository.delete(item);
    }

    @Transactional
    public void setPurchased(Long id, boolean purchased) {
        if (id == null) {
            throw new IllegalArgumentException("id is null");
        }
        var item = getItemById(id);
        item.setPurchased(purchased);
        shoppingItemRepository.save(item);
    }

    @Transactional
    public void resetShopping() {
        // JPA saves changes to these managed items when the transaction commits.
        shoppingItemRepository
                .findAll()
                .forEach(item -> {
                    item.setPurchased(false);
                });
    }

    @Transactional
    public void deletePurchasedItems() {
        shoppingItemRepository.deleteByPurchasedTrue();
    }


    @Transactional
    public List<ShoppingListItemResponse> getShoppingListResponse(Long storeId, boolean remainingOnly) {
        var items = getShoppingList(storeId);
        var storeCategories = storeCategoryService.getStoreCategories(storeId);

        Set<Long> placedCategoryIds = new HashSet<>();

        for (var storeCategory : storeCategories) {
            placedCategoryIds.add(storeCategory.getCategory().getId());
        }

        List<ShoppingListItemResponse> result = new ArrayList<>();

        for (var item : items) {
            if (remainingOnly && item.isPurchased()) {
                continue;
            }

            boolean categoryMissing = !placedCategoryIds.contains(item.getCategory().getId());

            result.add(ShoppingListItemResponse.from(item, categoryMissing));
        }

        return result;
    }

    public List<ShoppingItem> getShoppingList(Long storeId) {
        if (storeId == null) {
            throw new IllegalArgumentException("storeId is null");
        }

        // Start with the store's category order so unplaced categories end up at the back.
        var itemsByCategory = new LinkedHashMap<Long, List<ShoppingItem>>();
        for (var placement : storeCategoryService.getStoreCategories(storeId)) {
            itemsByCategory.put(placement.getCategory().getId(), new ArrayList<>());
        }
        // Keep the order items were added within each category.
        for (var item : shoppingItemRepository.findAllByOrderByCreatedAtAscIdAsc()) {
            var categoryId = item.getCategory().getId();
            var categoryItems = itemsByCategory.computeIfAbsent(categoryId, id -> new ArrayList<>());
            categoryItems.add(item);
        }
        var items = new ArrayList<ShoppingItem>();
        itemsByCategory.values().forEach(items::addAll);
        return items;
    }
}

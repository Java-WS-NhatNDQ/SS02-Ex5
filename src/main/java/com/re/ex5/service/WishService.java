package com.re.ex5.service;

import com.re.ex5.dto.CreateItemRequest;
import com.re.ex5.exception.BadRequestException;
import com.re.ex5.exception.NotFoundException;
import com.re.ex5.exception.WishLimitExceededException;
import com.re.ex5.model.Item;
import com.re.ex5.model.WishHistory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class WishService {
    private static final int MAX_WISHES = 3;

    private final AtomicInteger successCount = new AtomicInteger(0);
    private final List<WishHistory> history = Collections.synchronizedList(new ArrayList<>());
    private final Map<Long, Item> items = Collections.synchronizedMap(new LinkedHashMap<>());
    private final AtomicLong idGen = new AtomicLong(1);
    private final AtomicLong historyIdGen = new AtomicLong(1);

    public Item createItem(CreateItemRequest req) {
        if (req == null || req.getName() == null || req.getName().trim().isEmpty()) {
            recordRejected("POST /api/wishes/items", toData(req), HttpStatus.BAD_REQUEST.value(), "Missing 'name' field");
            throw new BadRequestException("Trường 'name' là bắt buộc.");
        }
        if (isLimitReached()) {
            recordRejected("POST /api/wishes/items", toData(req), HttpStatus.FORBIDDEN.value(), "Thần đèn đã hết lượt ước!");
            throw new WishLimitExceededException("Thần đèn đã hết lượt ước!");
        }
        Long id = idGen.getAndIncrement();
        Item item = new Item(id, req.getName().trim());
        items.put(id, item);
        successCount.incrementAndGet();
        recordSuccess("POST /api/wishes/items", toData(req), HttpStatus.CREATED.value(), "Item created with id=" + id);
        return item;
    }

    public Item toggleItem(Long id) {
        if (id == null) {
            recordRejected("PUT /api/wishes/items/{id}/status", "null id", HttpStatus.BAD_REQUEST.value(), "Missing id");
            throw new BadRequestException("Missing id");
        }
        Item existing = items.get(id);
        if (existing == null) {
            recordRejected("PUT /api/wishes/items/{id}/status", "id=" + id, HttpStatus.NOT_FOUND.value(), "Item not found");
            throw new NotFoundException("Item not found");
        }
        if (isLimitReached()) {
            recordRejected("PUT /api/wishes/items/{id}/status", "id=" + id, HttpStatus.FORBIDDEN.value(), "Thần đèn đã hết lượt ước!");
            throw new WishLimitExceededException("Thần đèn đã hết lượt ước!");
        }
        existing.setGranted(!existing.isGranted());
        successCount.incrementAndGet();
        recordSuccess("PUT /api/wishes/items/{id}/status", "id=" + id, HttpStatus.OK.value(), "Toggled granted=" + existing.isGranted());
        return existing;
    }

    public Map<String, Object> getLucky() {
        if (isLimitReached()) {
            recordRejected("GET /api/wishes/lucky", "", HttpStatus.FORBIDDEN.value(), "Thần đèn đã hết lượt ước!");
            throw new WishLimitExceededException("Thần đèn đã hết lượt ước!");
        }
        // Simple random lucky message
        String[] msgs = new String[]{"Bạn sẽ tìm được một cơ hội mới.", "Một người bạn sẽ giúp đỡ bạn.", "Một cánh cửa mới sắp mở.", "Một bất ngờ đang chờ bạn."};
        String chosen = msgs[new Random().nextInt(msgs.length)];
        successCount.incrementAndGet();
        recordSuccess("GET /api/wishes/lucky", "", HttpStatus.OK.value(), chosen);
        Map<String, Object> res = new HashMap<>();
        res.put("lucky", chosen);
        return res;
    }

    public List<WishHistory> getHistory() {
        synchronized (history) {
            return new ArrayList<>(history);
        }
    }

    private boolean isLimitReached() {
        return successCount.get() >= MAX_WISHES;
    }

    private void recordSuccess(String endpoint, String requestData, int httpStatus, String message) {
        history.add(new WishHistory(historyIdGen.getAndIncrement(), endpoint, requestData, "SUCCESS", httpStatus, message));
    }

    private void recordRejected(String endpoint, String requestData, int httpStatus, String message) {
        history.add(new WishHistory(historyIdGen.getAndIncrement(), endpoint, requestData, "REJECTED", httpStatus, message));
    }

    private String toData(Object o) {
        if (o == null) return "";
        try {
            return o.toString();
        } catch (Exception e) {
            return "<unserializable>";
        }
    }
}


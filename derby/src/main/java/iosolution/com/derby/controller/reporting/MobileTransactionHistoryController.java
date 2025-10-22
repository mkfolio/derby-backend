package iosolution.com.derby.controller.reporting;

import iosolution.com.derby.entity.reporting.MobileTransactionHistory;
import iosolution.com.derby.service.MobileTransactionServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mobile-history")
public class MobileTransactionHistoryController {

    @Autowired
    private MobileTransactionServices mobileTransactionServices;

    @GetMapping("/{mobileUserId}")
    public Page<MobileTransactionHistory> getAllTransactionHistoryByMobileUserId(@PathVariable int mobileUserId, Pageable pageable){
        return mobileTransactionServices.getAllTransactionByMobileUserId(mobileUserId, pageable);
    }

}

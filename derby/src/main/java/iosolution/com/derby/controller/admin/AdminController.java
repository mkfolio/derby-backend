package iosolution.com.derby.controller.admin;

import iosolution.com.derby.dto.UserDTO;
import iosolution.com.derby.entity.MinPayout;
import iosolution.com.derby.entity.transaction.Plasada;
import iosolution.com.derby.service.admin.AdminServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminServices adminServices;

    @GetMapping("/userList")
    public List<UserDTO> getAllUsers() {
        return adminServices.getAllUsers();
    }

    @GetMapping("/get/minPayout")
    public Optional<MinPayout> getMinPayout() {
        return adminServices.getMinPayout();
    }

    @PostMapping("/minPayout/{minPayout}")
    public void updateMinPayout(@PathVariable int minPayout){
        BigDecimal _minPayout = new BigDecimal(minPayout);
        adminServices.updateMinPayout(_minPayout);
    }


}

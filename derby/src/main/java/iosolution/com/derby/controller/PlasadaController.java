package iosolution.com.derby.controller;

import iosolution.com.derby.entity.transaction.Plasada;
import iosolution.com.derby.service.PlasadaServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Optional;

@RestController
@RequestMapping("/api/plasada")
public class PlasadaController {

    @Autowired
    private PlasadaServices plasadaServices;

//    @GetMapping("/{id}")
//    public Optional<Plasada> getPlasada(int id){
//        return plasadaServices.getPlasada(id);
//    }

    @Secured("ADMIN")
    @GetMapping("/get")
    public Optional<Plasada> getPlasada(){
        return plasadaServices.getPlasada();
    }

    @Secured("ADMIN")
    @PostMapping("/edit/{amount}")
    public void editPlasada(@PathVariable BigDecimal amount){
        plasadaServices.editPlasada(amount);
    }


}

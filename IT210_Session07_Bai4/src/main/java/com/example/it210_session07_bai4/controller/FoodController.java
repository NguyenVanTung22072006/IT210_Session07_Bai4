package com.example.it210_session07_bai4.controller;

import com.example.it210_session07_bai4.model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.io.File;
import java.util.*;

@Controller
@RequestMapping("/food")
public class FoodController {
    private static List<Food> foodList = new ArrayList<>();
    @GetMapping("/add")
    public String showForm() {
        return "food-add";
    }
    @PostMapping("/add")
    public String addFood(
            @RequestParam String name,
            @RequestParam String category,
            @RequestParam double price,
            @RequestParam("image") MultipartFile file,
            RedirectAttributes redirectAttributes
    ) {
        if (file.isEmpty()) return "error";
        if (price < 0) return "error";

        String originalName = file.getOriginalFilename();
        if (originalName == null ||
                !(originalName.endsWith(".jpg") || originalName.endsWith(".png") || originalName.endsWith(".jpeg"))) {
            return "error";
        }

        try {
            String uploadDir = "C:/RikkeiFood_Temp/";
            String newFileName = System.currentTimeMillis() + "_" + originalName;
            File dest = new File(uploadDir + newFileName);
            file.transferTo(dest);
            Food food = new Food(name, category, price, dest.getAbsolutePath());
            foodList.add(food);
            int id = foodList.size() - 1;
            redirectAttributes.addFlashAttribute("message", "Thêm thành công!");
            return "redirect:/food/detail?id=" + id;
        } catch (Exception e) {
            e.printStackTrace();
            return "error";
        }
    }

    @GetMapping("/detail")
    public String detail(@RequestParam("id") int id, Model model) {
        if (id < 0 || id >= foodList.size()) {
            return "error";
        }
        model.addAttribute("food", foodList.get(id));
        return "food-detail";
    }
}
package com.rikkeimall.exercise_01.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
public class CartController {

    // API 1: Thêm vào giỏ
    @PostMapping("/add-to-cart")
    public String addToCart(@RequestParam("productId") String productId,
                            HttpSession session) {

        // Lấy giỏ từ session
        List<String> cart = (List<String>) session.getAttribute("myCart");

        if (cart == null) {
            cart = new ArrayList<>();
        }

        cart.add(productId);

        // Lưu lại vào session
        session.setAttribute("myCart", cart);

        return "redirect:/checkout";
    }

    // API 2: Trang checkout
    @GetMapping("/checkout")
    public String viewCheckout(HttpSession session, Model model) {

        List<String> cart = (List<String>) session.getAttribute("myCart");

        if (cart == null || cart.isEmpty()) {
            model.addAttribute("message", "Giỏ hàng của bạn đang trống!");
        } else {
            model.addAttribute("message", "Bạn có " + cart.size() + " sản phẩm.");
        }

        return "checkout-page";
    }
}

/*Phần 1 – Vì sao bị “mất trí nhớ”?
Nguyên nhân chính không phải do code sai cú pháp,
mà do hiểu sai vòng đời của HttpServletRequest kết hợp với redirect.

Đi theo luồng chạy:

Khi user gọi /add-to-cart:

Bạn lưu giỏ hàng vào:
request.setAttribute("myCart", cart);
Dữ liệu này chỉ sống trong 1 request hiện tại

Sau đó:

return "redirect:/checkout";
redirect = trình duyệt tạo request mới hoàn toàn
Request cũ bị hủy → toàn bộ request attribute biến mất

Khi vào /checkout:

request.getAttribute("myCart");
Đây là request mới, nên luôn null
-> giỏ hàng = rỗng -> size = 0
Kết luận ngắn gọn:
Lỗi nằm ở dùng HttpServletRequest để lưu state
Kết hợp với redirect tạo request mới
Dẫn đến mất dữ liệu
*/

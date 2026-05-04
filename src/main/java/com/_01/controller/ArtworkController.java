package com._01.controller;

import com._01.entity.Artwork;
import com._01.service.ArtworkService;
import com._01.service.CategoryService;
import com._01.entity.Category;
import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;

@Controller
@RequestMapping("/artworks")
@RequiredArgsConstructor
public class  ArtworkController {

    private final ArtworkService artworkService;
    private final CategoryService categoryService;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @GetMapping
    public String listArtworks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Artwork> artworkPage;

        if ((keyword != null && !keyword.isBlank()) || (categoryId != null && categoryId != 0L)) {
            artworkPage = artworkService.searchArtworks(keyword, categoryId, pageable);
            model.addAttribute("keyword", keyword);
            model.addAttribute("categoryId", categoryId);
        } else {
            artworkPage = artworkService.getAllArtworks(pageable);
        }

        // categories for filter dropdown
        model.addAttribute("categories", categoryService.getAllCategories());

        model.addAttribute("artworkPage", artworkPage);
        return "artworks/list";
    }

    // Form thêm mới
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("artwork", new Artwork());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "artworks/form";
    }

    // Xử lý thêm mới
    @PostMapping("/add")
    public String addArtwork(@Valid @ModelAttribute("artwork") Artwork artwork,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes,
                             @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "artworks/form";
        }
        // handle file upload
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                java.nio.file.Path uploadPath = java.nio.file.Paths.get(uploadDir).toAbsolutePath().normalize();
                if (!java.nio.file.Files.exists(uploadPath)) {
                    java.nio.file.Files.createDirectories(uploadPath);
                }
                String original = imageFile.getOriginalFilename();
                String ext = "";
                if (original != null && original.contains(".")) {
                    ext = original.substring(original.lastIndexOf('.'));
                }
                String filename = java.util.UUID.randomUUID().toString() + ext;
                java.nio.file.Path filePath = uploadPath.resolve(filename);
                imageFile.transferTo(filePath.toFile());
                artwork.setCoverImage(filename);
            } catch (Exception e) {
                bindingResult.rejectValue("coverImage", "upload.error", "Không thể upload ảnh: " + e.getMessage());
                model.addAttribute("categories", categoryService.getAllCategories());
                return "artworks/form";
            }
        }
        // ensure category is managed entity
        if (artwork.getCategory() != null && artwork.getCategory().getId() != null && artwork.getCategory().getId() != 0L) {
            categoryService.getCategoryById(artwork.getCategory().getId()).ifPresent(artwork::setCategory);
        } else {
            artwork.setCategory(null);
        }

        artworkService.saveArtwork(artwork);
        redirectAttributes.addFlashAttribute("message", "Thêm tác phẩm thành công!");
        return "redirect:/artworks";
    }

    // Form cập nhật - hiển thị sẵn dữ liệu cũ
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Artwork> artworkOpt = artworkService.getArtworkById(id);
        if (artworkOpt.isPresent()) {
            model.addAttribute("artwork", artworkOpt.get());
            model.addAttribute("categories", categoryService.getAllCategories());
            return "artworks/form";
        } else {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy tác phẩm!");
            return "redirect:/artworks";
        }
    }

    // Xử lý cập nhật
    @PostMapping("/edit/{id}")
    public String updateArtwork(@PathVariable Long id,
                                @Valid @ModelAttribute("artwork") Artwork artwork,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes,
                                @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                                Model model) {
        if (bindingResult.hasErrors()) {
            // Giữ nguyên dữ liệu đã nhập, không cần gán lại id vì đã có trong form
            model.addAttribute("categories", categoryService.getAllCategories());
            return "artworks/form";
        }
        artwork.setId(id); // Đảm bảo đúng id để cập nhật
        // handle file upload if present
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                java.nio.file.Path uploadPath = java.nio.file.Paths.get(uploadDir).toAbsolutePath().normalize();
                if (!java.nio.file.Files.exists(uploadPath)) {
                    java.nio.file.Files.createDirectories(uploadPath);
                }
                String original = imageFile.getOriginalFilename();
                String ext = "";
                if (original != null && original.contains(".")) {
                    ext = original.substring(original.lastIndexOf('.'));
                }
                String filename = java.util.UUID.randomUUID().toString() + ext;
                java.nio.file.Path filePath = uploadPath.resolve(filename);
                imageFile.transferTo(filePath.toFile());
                artwork.setCoverImage(filename);
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("error", "Không thể upload ảnh: " + e.getMessage());
                return "redirect:/artworks";
            }
        }
        // ensure category is managed entity for update as well
        if (artwork.getCategory() != null && artwork.getCategory().getId() != null && artwork.getCategory().getId() != 0L) {
            categoryService.getCategoryById(artwork.getCategory().getId()).ifPresent(artwork::setCategory);
        } else {
            artwork.setCategory(null);
        }

        try {
            artworkService.updateArtwork(artwork);
            redirectAttributes.addFlashAttribute("message", "Cập nhật tác phẩm thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Cập nhật thất bại: " + e.getMessage());
        }
        return "redirect:/artworks";
    }

    // Xóa tác phẩm (POST để an toàn, có xác nhận từ form)
    @PostMapping("/delete/{id}")
    public String deleteArtwork(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            artworkService.deleteArtwork(id);
            redirectAttributes.addFlashAttribute("message", "Xóa tác phẩm thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Xóa thất bại: " + e.getMessage());
        }
        return "redirect:/artworks";
    }
}

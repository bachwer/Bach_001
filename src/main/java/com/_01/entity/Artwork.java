package com._01.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Entity
@Table(name = "artworks")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Artwork {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên tác phẩm không được để trống")
    @Size(min = 5, max = 150, message = "Tên phải từ 5 đến 150 ký tự")
    @Column(nullable = false, length = 150)
    private String title;

    @NotBlank(message = "Tên họa sĩ không được để trống")
    @Column(nullable = false)
    private String artist;

    // Giá bán (có thể để trống)
    private Double price;

    @NotNull(message = "Ngày phát hành không được để trống")
    @PastOrPresent(message = "Ngày phát hành không được ở tương lai")
    @DateTimeFormat(pattern = "dd/MM/yyyy")
    @Column(name = "date", nullable = false)
    private LocalDate releaseDate;

    // Tên file ảnh được lưu
    private String coverImage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    // Trạng thái hiển thị (mặc định true)
    private Boolean status = true;
}

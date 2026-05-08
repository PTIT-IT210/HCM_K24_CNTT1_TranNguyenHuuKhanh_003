package com.coursemanagement.re.controller;

import com.coursemanagement.re.model.Course;
import com.coursemanagement.re.service.CourseService;
import jakarta.servlet.ServletContext;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private ServletContext servletContext;

    @GetMapping
    public String listCourses(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        List<Course> courses = (keyword != null && !keyword.trim().isEmpty())
                ? courseService.searchCourses(keyword)
                : courseService.getAllCourses();
        model.addAttribute("courses", courses);
        model.addAttribute("keyword", keyword);
        return "Course-list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("course", new Course());
        return "Course-form";
    }

    @PostMapping
    public String createCourse(@Valid @ModelAttribute("course") Course course,
                               BindingResult result,
                               @RequestParam(value = "thumbnailFile", required = false) MultipartFile file,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            result.getFieldErrors().forEach(error ->
                    redirectAttributes.addFlashAttribute(error.getField() + "_error", error.getDefaultMessage())
            );
            redirectAttributes.addFlashAttribute("course", course);
            return "redirect:/courses/new";
        }

        handleFileUpload(course, file);
        courseService.saveCourse(course);
        redirectAttributes.addFlashAttribute("message", "Khóa học đã được thêm thành công!");
        return "redirect:/courses";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Course course = courseService.getCourseById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid course Id:" + id));
        model.addAttribute("course", course);
        return "Course-form";
    }

    @PostMapping("/{id}")
    public String updateCourse(@PathVariable("id") Long id,
                               @Valid @ModelAttribute("course") Course course,
                               BindingResult result,
                               @RequestParam(value = "thumbnailFile", required = false) MultipartFile file,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (result.hasErrors()) {
            model.addAttribute("course", course);
            return "Course-form";
        }

        // Lấy thông tin khóa học cũ để giữ lại ảnh nếu không upload ảnh mới
        Course existingCourse = courseService.getCourseById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid course Id:" + id));

        if (file != null && !file.isEmpty()) {
            handleFileUpload(course, file);
        } else {
            course.setThumbnail(existingCourse.getThumbnail());
        }

        course.setID(id);
        courseService.saveCourse(course);
        redirectAttributes.addFlashAttribute("message", "Khóa học đã được cập nhật thành công!");
        return "redirect:/courses";
    }

    @PostMapping("/{id}/delete")
    public String deleteCourse(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        courseService.deleteCourse(id);
        redirectAttributes.addFlashAttribute("message", "Khóa học đã được xóa thành công!");
        return "redirect:/courses";
    }

    private void handleFileUpload(Course course, MultipartFile file) {
        if (file != null && !file.isEmpty()) {
            String originalFilename = file.getOriginalFilename();
            if (originalFilename != null && (originalFilename.toLowerCase().endsWith(".jpg") || originalFilename.toLowerCase().endsWith(".png"))) {
                try {
                    String filename = System.currentTimeMillis() + "_" + originalFilename;
                    String realPath = servletContext.getRealPath("/images/thumbnails/");
                    java.nio.file.Path path = java.nio.file.Paths.get(realPath, filename);
                    java.nio.file.Files.createDirectories(path.getParent());
                    java.nio.file.Files.write(path, file.getBytes());
                    course.setThumbnail(filename);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
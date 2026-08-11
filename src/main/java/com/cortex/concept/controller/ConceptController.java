package com.cortex.concept.controller;

import com.cortex.concept.domain.ConceptStatus;
import com.cortex.concept.dto.ConceptForm;
import com.cortex.concept.service.ConceptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 개념 화면 컨트롤러 (SCR-04 / SCR-05 / SCR-06).
 *
 * <p>화면 라우팅은 DOC-03 §4 화면 전환 흐름을 따른다.
 * REST가 필요한 경우는 {@link ConceptApiController}에서 별도로 제공한다.
 */
@Controller
@RequestMapping("/concepts")
@RequiredArgsConstructor
public class ConceptController {

    private static final int PAGE_SIZE = 20;

    private final ConceptService conceptService;

    /** 좌측 내비 카테고리는 모든 화면에서 필요하다. */
    @ModelAttribute("categories")
    public List<ConceptService.CategoryCount> categories() {
        return conceptService.categories();
    }

    @ModelAttribute("statuses")
    public ConceptStatus[] statuses() {
        return ConceptStatus.values();
    }

    /* ─────────── SCR-04 목록 ─────────── */

    @GetMapping
    public String list(@RequestParam(required = false) String category,
                       @RequestParam(required = false) ConceptStatus status,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {

        var pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE,
                Sort.by(Sort.Direction.DESC, "updatedAt"));
        Page<?> result = conceptService.list(category, status, pageable);

        model.addAttribute("page", result);
        model.addAttribute("concepts", result.getContent());
        model.addAttribute("activeCategory", category);
        model.addAttribute("activeStatus", status);
        return "concept/list";
    }

    /* ─────────── SCR-05 상세 ─────────── */

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("concept", conceptService.getDetail(id));
        return "concept/detail";
    }

    /* ─────────── SCR-06 작성 ─────────── */

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new ConceptForm());
        model.addAttribute("editing", false);
        return "concept/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") ConceptForm form,
                         BindingResult binding,
                         Model model) {
        if (binding.hasErrors()) {
            model.addAttribute("editing", false);
            return "concept/form";
        }
        Long id = conceptService.create(form);
        return "redirect:/concepts/" + id;
    }

    /* ─────────── SCR-06 수정 ─────────── */

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", conceptService.getForm(id));
        model.addAttribute("conceptId", id);
        model.addAttribute("editing", true);
        return "concept/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") ConceptForm form,
                         BindingResult binding,
                         Model model) {
        if (binding.hasErrors()) {
            model.addAttribute("conceptId", id);
            model.addAttribute("editing", true);
            return "concept/form";
        }
        conceptService.update(id, form);
        return "redirect:/concepts/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        conceptService.delete(id);
        return "redirect:/concepts";
    }
}

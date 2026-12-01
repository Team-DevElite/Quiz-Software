package com.DevElite.Quiz.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.DevElite.Quiz.domain.Category;
import com.DevElite.Quiz.domain.CategoryRepository;
import com.DevElite.Quiz.domain.Quiz;
import com.DevElite.Quiz.domain.QuizRepository;
import com.DevElite.Quiz.web.dto.SpringErrorResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Student-facing JSON endpoints for categories at /api/categories
 * (issue #45, user story #25: students browse the list of added categories).
 *
 * <p>Reads go straight through {@link CategoryRepository}; the teacher-side
 * CategoryService (add/list/delete with quiz detachment) is separate work.
 * Category.quizzes is @JsonIgnore'd, so responses are flat
 * {@code {id, name, description}} objects.</p>
 */
// Allow the React/Vite student dashboard (different origin) to call these endpoints.
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/categories")
@Tag(name = "Categories", description = "Browse categories and their published quizzes")
public class CategoryRestController {

    private final CategoryRepository categoryRepository;
    private final QuizRepository quizRepository;

    /**
     * @param categoryRepository persistence for categories
     * @param quizRepository persistence for quizzes (used for the quizzes-of-category list)
     */
    public CategoryRestController(CategoryRepository categoryRepository, QuizRepository quizRepository) {
        this.categoryRepository = categoryRepository;
        this.quizRepository = quizRepository;
    }

    /**
     * Lists all categories.
     * @return every category, or an empty list when none have been added
     */
    @GetMapping
    @Operation(summary = "List all categories",
            description = "Returns all categories, or an empty list when no categories have been added.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categories retrieved successfully",
                content = @Content(mediaType = "application/json",
                        array = @ArraySchema(schema = @Schema(implementation = Category.class))))
    })
    public Iterable<Category> getCategories() {
        return categoryRepository.findAll();
    }

    /**
     * Returns a single category, e.g. for the header of a category's quiz page.
     * @param id category identifier
     * @return the category
     * @throws ResponseStatusException 404 Not Found if no category has this id
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get a category by ID",
            description = "Returns the category with the specified ID, including its name and description.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Category retrieved successfully",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = Category.class))),
        @ApiResponse(responseCode = "400", description = "Category ID is not a valid integer",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No category exists with the specified ID",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class)))
    })
    public Category getCategory(@PathVariable Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Category with id " + id + " not found"));
    }

    /**
     * Lists the published quizzes of a category (user story #26).
     * @param id category identifier
     * @return published quizzes in the category, or an empty list when there are none
     * @throws ResponseStatusException 404 Not Found if no category has this id
     */
    @GetMapping("/{id}/quizzes")
    @Operation(summary = "List published quizzes in a category",
            description = "Returns the published quizzes belonging to the specified category, "
                    + "or an empty list when the category has no published quizzes.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Published quizzes retrieved successfully",
                content = @Content(mediaType = "application/json",
                        array = @ArraySchema(schema = @Schema(implementation = Quiz.class)))),
        @ApiResponse(responseCode = "400", description = "Category ID is not a valid integer",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No category exists with the specified ID",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class)))
    })
    public Iterable<Quiz> getQuizzesOfCategory(@PathVariable Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Category with id " + id + " not found");
        }
        return quizRepository.findByCategoryIdAndIsPublishedTrue(id);
    }
}

package com.meipao.edu.enrollment.controller;

import com.meipao.edu.admin.repository.UserRepository;
import com.meipao.edu.core.exception.BusinessException;
import com.meipao.edu.core.exception.ErrorCode;
import com.meipao.edu.core.model.dto.ApiResponse;
import com.meipao.edu.crm.model.entity.Student;
import com.meipao.edu.crm.repository.StudentRepository;
import com.meipao.edu.enrollment.model.dto.ClassVO;
import com.meipao.edu.enrollment.model.entity.Clazz;
import com.meipao.edu.enrollment.model.entity.EnrollmentOrder;
import com.meipao.edu.enrollment.repository.ClassRepository;
import com.meipao.edu.enrollment.repository.CourseRepository;
import com.meipao.edu.enrollment.repository.OrderRepository;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/enrollment/classes")
@RequiredArgsConstructor
public class ClassController {

    private final ClassRepository classRepository;
    private final CourseRepository courseRepository;
    private final OrderRepository orderRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    @GetMapping
    public ApiResponse<List<ClassVO>> list(@RequestParam(required = false) String keyword) {
        List<Clazz> classes;
        if (keyword != null && !keyword.isBlank())
            classes = classRepository.findByNameContainingAndDeletedFalse(keyword);
        else
            classes = classRepository.findByDeletedFalse();

        List<ClassVO> vos = classes.stream().map(c -> {
            String courseName = courseRepository.findById(c.getCourseId())
                    .map(course -> course.getName()).orElse("未知课程");
            String teacherName = userRepository.findById(c.getTeacherId())
                    .map(user -> user.getUsername()).orElse("未知教师");
            int occupied = orderRepository.findEnrolledStudentIdsByClassId(c.getId()).size();
            return ClassVO.from(c, courseName, teacherName, occupied);
        }).collect(Collectors.toList());
        return ApiResponse.success(vos);
    }

    @GetMapping("/{id}/students")
    public ApiResponse<List<Student>> listStudents(@PathVariable Long id) {
        List<Long> studentIds = orderRepository.findEnrolledStudentIdsByClassId(id);
        if (studentIds.isEmpty()) return ApiResponse.success(Collections.emptyList());
        List<Student> students = studentRepository.findByIdInAndDeletedFalse(studentIds);
        students = students.stream()
                .filter(s -> s.getStatus() == Student.StudentStatus.ACTIVE)
                .collect(Collectors.toList());
        return ApiResponse.success(students);
    }

    /**
     * 退班：取消学员在该班级的活跃订单
     */
    @DeleteMapping("/{classId}/students/{studentId}")
    public ApiResponse<String> withdrawStudent(@PathVariable Long classId, @PathVariable Long studentId) {
        List<EnrollmentOrder> orders = orderRepository.findActiveByClassIdAndStudentId(classId, studentId);
        if (orders.isEmpty()) {
            throw new BusinessException(ErrorCode.ENR_ORDER_NOT_FOUND);
        }
        for (EnrollmentOrder order : orders) {
            order.setStatus(EnrollmentOrder.OrderStatus.CANCELLED);
            orderRepository.save(order);
        }
        return ApiResponse.success("已退班");
    }

    /**
     * 调班：取消旧班级的订单，创建新班级的订单
     */
    @PostMapping("/{classId}/students/{studentId}/transfer")
    public ApiResponse<String> transferStudent(@PathVariable Long classId, @PathVariable Long studentId,
                                                @RequestBody @NotNull TransferRequest req) {
        // 1. 退旧班
        List<EnrollmentOrder> oldOrders = orderRepository.findActiveByClassIdAndStudentId(classId, studentId);
        if (oldOrders.isEmpty()) {
            throw new BusinessException(ErrorCode.ENR_ORDER_NOT_FOUND);
        }
        for (EnrollmentOrder order : oldOrders) {
            order.setStatus(EnrollmentOrder.OrderStatus.CANCELLED);
            orderRepository.save(order);
        }
        // 2. 校验新班级容量
        int newOccupied = orderRepository.findEnrolledStudentIdsByClassId(req.targetClassId()).size();
        Clazz newClass = classRepository.findById(req.targetClassId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ENR_ORDER_NOT_FOUND));
        if (newOccupied >= newClass.getMaxCapacity()) {
            throw new BusinessException(ErrorCode.ENR_CLASS_FULL);
        }
        // 3. 创建新订单（沿用 oldOrders 的第一个校区）
        EnrollmentOrder old = oldOrders.get(0);
        String newOrderNo = "TRF" + System.currentTimeMillis();
        EnrollmentOrder newOrder = EnrollmentOrder.builder()
                .orderNo(newOrderNo)
                .studentId(studentId)
                .classId(req.targetClassId())
                .totalAmount(old.getTotalAmount())
                .discountAmount(old.getDiscountAmount())
                .paidAmount(old.getPaidAmount())
                .status(EnrollmentOrder.OrderStatus.PENDING)
                .build();
        newOrder.setCampusId(old.getCampusId());
        orderRepository.save(newOrder);
        return ApiResponse.success("已调班");
    }

    @PostMapping
    public ApiResponse<Clazz> create(@RequestBody Clazz clazz) {
        return ApiResponse.success(classRepository.save(clazz));
    }

    @PutMapping("/{id}")
    public ApiResponse<Clazz> update(@PathVariable Long id, @RequestBody Clazz clazz) {
        Clazz existing = classRepository.findById(id).orElseThrow();
        existing.setName(clazz.getName());
        existing.setTeacherId(clazz.getTeacherId());
        existing.setRoom(clazz.getRoom());
        existing.setMaxCapacity(clazz.getMaxCapacity());
        existing.setSemesterStart(clazz.getSemesterStart());
        existing.setSemesterEnd(clazz.getSemesterEnd());
        return ApiResponse.success(classRepository.save(existing));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable Long id) {
        Clazz clazz = classRepository.findById(id).orElseThrow();
        clazz.setDeleted(true);
        classRepository.save(clazz);
        return ApiResponse.success("deleted");
    }

    public record TransferRequest(@NotNull Long targetClassId) {}
}

package payroll;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import payroll.employee.EmployeeRepository;
import payroll.order.OrderRepository;
import payroll.order.Status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class PayrollApiTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private OrderRepository orders;

    @Autowired
    private EmployeeRepository employees;

    private Long orderId(Status status) {
        return orders.findAll().stream()
                .filter(order -> order.getStatus() == status)
                .findFirst().orElseThrow().getId();
    }

    @Test
    void listsPreloadedEmployees() throws Exception {
        mvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.employeeList.length()").value(2))
                .andExpect(jsonPath("$._embedded.employeeList[0].name").value("Bilbo Baggins"));
    }

    @Test
    void unknownEmployeeGives404() throws Exception {
        mvc.perform(get("/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Could not find employee 99"));
    }

    @Test
    void createsUpdatesAndDeletesEmployee() throws Exception {
        mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Samwise Gamgee\",\"role\":\"gardener\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.firstName").value("Samwise"));

        Long id = employees.findAll().get(0).getId();

        mvc.perform(put("/employees/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bilbo Baggins\",\"role\":\"ring bearer\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ring bearer"));

        mvc.perform(delete("/employees/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/employees/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void cancelsOrderOnlyOnce() throws Exception {
        Long id = orderId(Status.IN_PROGRESS);

        mvc.perform(get("/orders/{id}", id))
                .andExpect(jsonPath("$._links.cancel").exists())
                .andExpect(jsonPath("$._links.complete").exists());

        mvc.perform(delete("/orders/{id}/cancel", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$._links.cancel").doesNotExist());

        mvc.perform(delete("/orders/{id}/cancel", id)).andExpect(status().isMethodNotAllowed());
    }

    @Test
    void cannotCompleteCompletedOrder() throws Exception {
        mvc.perform(put("/orders/{id}/complete", orderId(Status.COMPLETED))).andExpect(status().isMethodNotAllowed());
    }
}

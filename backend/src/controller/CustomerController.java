
package controller;

import dto.ResponseDTO;
import entity.Customer;
import exception.HanoutException;
import service.CustomerService;
import service.ICustomerService;
import util.Constants;
import util.JsonParser;
import util.JsonSerializer;

public class CustomerController {

    private final ICustomerService customerService;

    public CustomerController() {
        this.customerService = new CustomerService();
    }

    // GET /api/clients
    public String getAll() {
        try {
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    customerService.getTousClients()
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_500, e.getMessage());
        }
    }

    // GET /api/clients/:id
    public String getById(int id) {
        try {
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    customerService.getClient(id)
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_404, e.getMessage());
        }
    }

    // GET /api/clients/search?nom=
    public String getByNom(String nom) {
        try {
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    customerService.getClientsByNom(nom)
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    // GET /api/clients/:id/reglements
    public String getReglements(int clientId) {
        try {
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    customerService.getHistoriqueReglements(clientId)
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_404, e.getMessage());
        }
    }

    // POST /api/clients
    public String create(String body) {
        try {
            Customer customer = JsonParser.parseCustomer(body);
            customerService.ajouterClient(customer);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_201,
                    "Client créé avec succès",
                    customer
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    // PUT /api/clients/:id
    public String update(int id, String body) {
        try {
            Customer customer = JsonParser.parseCustomer(body);
            customer.setClient_id(id);
            customerService.modifierClient(customer);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Client modifié avec succès",
                    customer
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    // DELETE /api/clients/:id
    public String delete(int id) {
        try {
            customerService.supprimerClient(id);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Client supprimé avec succès"
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    // POST /api/clients/:id/regler-dette
    public String reglerDette(int id, String body) {
        try {
            float montant = JsonParser.extractFloatValue(body, "montant");
            customerService.reglerDette(id, montant);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Dette réglée avec succès"
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    private String error(int status, String message) {
        return JsonSerializer.toJson(new ResponseDTO(status, message));
    }
}

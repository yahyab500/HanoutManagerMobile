package dao;

import entity.DebtSettlement;

import java.util.List;

public interface IDebtSettlementDAO {
    void save(DebtSettlement r);
    List<DebtSettlement> findByClient(int clientId);
    DebtSettlement findById(int id);
}

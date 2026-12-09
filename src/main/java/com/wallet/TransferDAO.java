package com.wallet;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class TransferDAO {
    public void transferMoney(
    long senderWalletId,
    long receiverWalletId,
    BigDecimal amount)
    {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Amount must be greater than zero");
            }

        if (senderWalletId == receiverWalletId) {
            throw new IllegalArgumentException(
                "Sender and receiver cannot be the same"
            );
        }

        String stmt2="""
        update wallets
                set balance = balance + ?
                where id= ?
                and status = 'active'
        """;

        String stmt1="""
                update wallets
                set balance = balance - ?
                where (id= ?) and (balance >= ?) and (status = 'active')
        """;

        try(Connection connection=DBConnection.getConnection();
            PreparedStatement ps1=connection.prepareStatement(stmt1);
            PreparedStatement ps2=connection.prepareStatement(stmt2))
            {
                connection.setAutoCommit(false);

                try
                {
                    ps1.setBigDecimal(1,amount);
                    ps1.setLong(2,senderWalletId);
                    ps1.setBigDecimal(3,amount);

                    ps2.setBigDecimal(1,amount);
                    ps2.setLong(2,receiverWalletId);


                    int rowsaffected1=ps1.executeUpdate();
                    int rowsaffected2=ps2.executeUpdate();

                    if(rowsaffected1 ==1  || rowsaffected2 ==1)
                    {
                        System.out.println("The transfer is successful");
                        connection.commit();
                    }
                }
                catch (SQLException e) {
                    connection.rollback();
                    throw e;
                }
            }
            catch (SQLException e) {
                e.printStackTrace();
            }
    }
}

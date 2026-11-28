package com.tecnm.merida.restaurant_backend.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class DetallePedidoPK implements Serializable {

    @Column(name = "id_pedido")
    private Integer idPedido;

    @Column(name = "id_platillo")
    private Integer idPlatillo;

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof DetallePedidoPK key)) return false;
        return Objects.equals(idPedido, key.idPedido)
                && Objects.equals(idPlatillo, key.idPlatillo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPedido, idPlatillo);
    }

    public Integer getIdPedido() { return idPedido; }
    public void setIdPedido(Integer idPedido) { this.idPedido = idPedido; }

    public Integer getIdPlatillo() { return idPlatillo; }
    public void setIdPlatillo(Integer idPlatillo) { this.idPlatillo = idPlatillo; }
}
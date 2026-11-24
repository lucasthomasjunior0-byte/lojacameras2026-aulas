package com.curso.lojacameras.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "categoria_camera")
public class CategoriaCamera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @OneToMany(mappedBy = "categoria", fetch = FetchType.LAZY)
    private List<Camera> cameras = new ArrayList<>();

    protected CategoriaCamera() {
    }

    public CategoriaCamera(String nome) {
        this.nome = validarTextoObrigatorio(nome, "Nome da categoria é obrigatório");
        this.status = Status.ATIVO;
    }

    public void adicionarCamera(Camera camera) {
        Objects.requireNonNull(camera, "Câmera é obrigatória");
        validarInclusao(camera);
        camera.associarA(this);
        adicionarInternamente(camera);
    }

    public void alterarNome(String novoNome) {
        this.nome = validarTextoObrigatorio(novoNome, "Nome da categoria é obrigatório");
    }

    public void ativar() {
        this.status = Status.ATIVO;
    }

    public void inativar() {
        this.status = Status.INATIVO;
    }

    public String getNome() {
        return nome;
    }

    public Long getId() {
        return id;
    }

    public Status getStatus() {
        return status;
    }

    public List<Camera> getCameras() {
        return List.copyOf(cameras);
    }

    void validarInclusao(Camera camera) {
        boolean skuJaUtilizado = cameras.stream()
                .anyMatch(item -> item != camera
                        && item.getSku().equals(camera.getSku()));

        if (skuJaUtilizado) {
            throw new IllegalArgumentException("SKU já utilizado na categoria");
        }
    }

    void adicionarInternamente(Camera camera) {
        if (!cameras.contains(camera)) {
            cameras.add(camera);
        }
    }

    void removerInternamente(Camera camera) {
        cameras.remove(camera);
    }

    private static String validarTextoObrigatorio(String texto, String mensagem) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }
        return texto.trim();
    }
}

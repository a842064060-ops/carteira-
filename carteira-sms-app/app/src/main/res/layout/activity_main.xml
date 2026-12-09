<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#0B1F3A"
    android:fillViewport="true">

<LinearLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="16dp">

    <!-- Topo: líquido do período e pílulas -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:background="@drawable/fundo_topo"
        android:padding="20dp">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Moz Wallet"
            android:textColor="#FFFFFF"
            android:textSize="18sp"
            android:fontFamily="@font/poppins_medium" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="LÍQUIDO DO PERÍODO"
            android:textColor="#B0C4DE"
            android:textSize="12sp"
            android:letterSpacing="0.08"
            android:fontFamily="@font/poppins_medium" />

        <TextView
            android:id="@+id/textoLiquido"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="4dp"
            android:text="0.00 MT"
            android:textColor="#FFFFFF"
            android:textSize="36sp"
            android:fontFamily="@font/poppins_medium" />

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:orientation="horizontal">

            <TextView
                android:id="@+id/textoMedia"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/fundo_pilula"
                android:paddingStart="12dp"
                android:paddingEnd="12dp"
                android:paddingTop="6dp"
                android:paddingBottom="6dp"
                android:text="Média 0.00 MT/dia"
                android:textColor="#FFFFFF"
                android:textSize="12sp" />

            <TextView
                android:id="@+id/textoQuantidade"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="8dp"
                android:background="@drawable/fundo_pilula"
                android:paddingStart="12dp"
                android:paddingEnd="12dp"
                android:paddingTop="6dp"
                android:paddingBottom="6dp"
                android:text="0 transações"
                android:textColor="#FFFFFF"
                android:textSize="12sp" />
        </LinearLayout>
    </LinearLayout>

    <!-- Botões de período -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:orientation="horizontal">

        <TextView
            android:id="@+id/botaoHoje"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:background="@drawable/fundo_pilula"
            android:gravity="center"
            android:padding="10dp"
            android:text="Hoje"
            android:textColor="#FFFFFF"
            android:textSize="14sp" />

        <TextView
            android:id="@+id/botaoSemana"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:layout_marginStart="8dp"
            android:background="@drawable/fundo_pilula"
            android:gravity="center"
            android:padding="10dp"
            android:text="Semana"
            android:textColor="#FFFFFF"
            android:textSize="14sp" />

        <TextView
            android:id="@+id/botaoMes"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:layout_marginStart="8dp"
            android:background="@drawable/fundo_pilula"
            android:gravity="center"
            android:padding="10dp"
            android:text="Mês"
            android:textColor="#FFFFFF"
            android:textSize="14sp" />
    </LinearLayout>

    <!-- Escolha do mês (aparece só quando Mês está selecionado) -->
    <LinearLayout
        android:id="@+id/navMes"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:visibility="gone">

        <TextView
            android:id="@+id/botaoMesAnterior"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:padding="8dp"
            android:text="‹"
            android:textColor="#FFFFFF"
            android:textSize="22sp" />

        <TextView
            android:id="@+id/textoMes"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:gravity="center"
            android:textColor="#FFFFFF"
            android:textSize="15sp"
            android:fontFamily="@font/poppins_medium" />

        <TextView
            android:id="@+id/botaoMesProximo"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:padding="8dp"
            android:text="›"
            android:textColor="#FFFFFF"
            android:textSize="22sp" />
    </LinearLayout>

    <!-- Pesquisa por nome ou número -->
    <EditText
        android:id="@+id/campoPesquisa"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
        android:background="@drawable/fundo_pilula"
        android:hint="Pesquisar nome ou número"
        android:imeOptions="actionSearch"
        android:inputType="text"
        android:maxLines="1"
        android:paddingStart="16dp"
        android:paddingEnd="16dp"
        android:paddingTop="12dp"
        android:paddingBottom="12dp"
        android:textColor="#FFFFFF"
        android:textColorHint="#B0C4DE"
        android:textSize="15sp" />

    <TextView
        android:id="@+id/botaoAtualizar"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
        android:background="@drawable/fundo_pilula_ativa"
        android:gravity="center"
        android:padding="14dp"
        android:text="Ler mensagens e atualizar"
        android:textColor="#FFFFFF"
        android:textSize="15sp"
        android:fontFamily="@font/poppins_medium" />

    <!-- Entradas e saídas com barra de progresso -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="12dp"
        android:orientation="horizontal">

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:background="@drawable/fundo_cartao"
            android:orientation="vertical"
            android:padding="14dp">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="ENTRADAS"
                android:textColor="#B0C4DE"
                android:textSize="11sp" />

            <TextView
                android:id="@+id/textoEntrou"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="0.00 MT"
                android:textColor="#2ECC71"
                android:textSize="16sp"
                android:fontFamily="@font/poppins_medium" />

            <ProgressBar
                android:id="@+id/progressoEntrou"
                style="?android:attr/progressBarStyleHorizontal"
                android:layout_width="match_parent"
                android:layout_height="6dp"
                android:layout_marginTop="8dp"
                android:max="100"
                android:progress="0"
                android:progressTint="#2ECC71"
                android:progressBackgroundTint="#1C3D6E" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:layout_marginStart="10dp"
            android:background="@drawable/fundo_cartao"
            android:orientation="vertical"
            android:padding="14dp">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="SAÍDAS"
                android:textColor="#B0C4DE"
                android:textSize="11sp" />

            <TextView
                android:id="@+id/textoSaiu"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="0.00 MT"
                android:textColor="#E74C3C"
                android:textSize="16sp"
                android:fontFamily="@font/poppins_medium" />

            <ProgressBar
                android:id="@+id/progressoSaiu"
                style="?android:attr/progressBarStyleHorizontal"
                android:layout_width="match_parent"
                android:layout_height="6dp"
                android:layout_marginTop="8dp"
                android:max="100"
                android:progress="0"
                android:progressTint="#E74C3C"
                android:progressBackgroundTint="#1C3D6E" />
        </LinearLayout>
    </LinearLayout>

    <!-- Movimentos separados por tipo -->
    <TextView
        android:id="@+id/textoTipos"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="12dp"
        android:background="@drawable/fundo_cartao"
        android:padding="14dp"
        android:lineSpacingExtra="4dp"
        android:textColor="#FFFFFF"
        android:textSize="14sp" />

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="20dp"
        android:layout_marginBottom="8dp"
        android:text="DIA POR DIA"
        android:textColor="#B0C4DE"
        android:textSize="13sp"
        android:letterSpacing="0.08"
        android:fontFamily="@font/poppins_medium" />

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/listaDias"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:nestedScrollingEnabled="false"
        android:overScrollMode="never" />

</LinearLayout>
</androidx.core.widget.NestedScrollView>

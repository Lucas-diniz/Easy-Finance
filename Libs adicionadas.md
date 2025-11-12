# Bibliotecas Adicionadas ao Projeto EasyFinance

Este documento descreve todas as bibliotecas adicionadas ao projeto e suas configurações.

## Injeção de Dependência - Hilt

**Versão:** 2.53.1

### Dependências Adicionadas

- `hilt-android` - Core do Hilt para Android
- `hilt-compiler` - Processador de anotações do Hilt (KSP)
- `hilt-navigation-compose` (v1.2.0) - Integração do Hilt com Jetpack Compose Navigation

### Configuração

1. **Plugin aplicado em `build.gradle.kts`:**
   ```kotlin
   alias(libs.plugins.hilt)
   ```

2. **Inicialização:**
   - Criada classe `EasyFinanceApplication` com anotação `@HiltAndroidApp`
   - Registrada no `AndroidManifest.xml` como `android:name=".EasyFinanceApplication"`
   - `MainActivity` anotada com `@AndroidEntryPoint`

### Uso

Para usar injeção de dependência:

```kotlin
// Em ViewModels
@HiltViewModel
class MyViewModel @Inject constructor(
    private val repository: MyRepository
) : ViewModel()

// Em Activities/Fragments
@AndroidEntryPoint
class MyActivity : ComponentActivity()

// Módulos
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(): MyDatabase { ... }
}
```

---

## Banco de Dados Local - Room

**Versão:** 2.6.1

### Dependências Adicionadas

- `room-runtime` - Runtime do Room
- `room-ktx` - Extensões Kotlin para Room (suporte a Coroutines e Flow)
- `room-compiler` - Processador de anotações do Room (KSP)

### Configuração

O Room está pronto para uso. Para criar um banco de dados:

### Exemplo de Uso

```kotlin
// 1. Criar Entity
@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val description: String,
    val date: Long
)

// 2. Criar DAO
@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Insert
    suspend fun insert(transaction: Transaction)

    @Delete
    suspend fun delete(transaction: Transaction)
}

// 3. Criar Database
@Database(entities = [Transaction::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
}

// 4. Prover no módulo Hilt
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "easyfinance_database"
        ).build()
    }

    @Provides
    fun provideTransactionDao(database: AppDatabase): TransactionDao {
        return database.transactionDao()
    }
}
```

---

## Linter - ktlint

**Versão:** 12.1.2

### Configuração

Plugin ktlint aplicado para garantir consistência de código seguindo as convenções Kotlin.

### Comandos Disponíveis

```bash
# Verificar estilo do código
./gradlew ktlintCheck

# Corrigir automaticamente problemas de estilo
./gradlew ktlintFormat
```

### Configuração Personalizada (Opcional)

Para customizar regras, criar arquivo `.editorconfig` na raiz do projeto:

```properties
[*.{kt,kts}]
indent_size = 4
max_line_length = 120
```

---

## Processamento de Anotações - KSP

**Versão:** 2.0.21-1.0.28

KSP (Kotlin Symbol Processing) foi adicionado como substituto mais rápido ao KAPT para processamento de anotações do Hilt e Room.

### Plugin aplicado

```kotlin
alias(libs.plugins.ksp)
```

---

## Estrutura de Pastas Criada

```
app/src/main/java/io/easy/finance/
├── data/          # Camada de dados (Repositories, Data Sources, DTOs)
├── domain/        # Camada de domínio (Use Cases, Models, Repository Interfaces)
└── ui/            # Camada de apresentação (Activities, Composables, ViewModels)
```

### Arquitetura Recomendada

- **domain/** - Regras de negócio, use cases, modelos de domínio
- **data/** - Implementação de repositórios, fontes de dados (Room, API)
- **ui/** - ViewModels, telas Compose, navegação

---

## Versões das Bibliotecas

Todas as versões estão centralizadas em `gradle/libs.versions.toml`:

```toml
[versions]
hilt = "2.53.1"
hiltNavigationCompose = "1.2.0"
room = "2.6.1"
ksp = "2.0.21-1.0.28"
ktlint = "12.1.2"
```

---

## Próximos Passos Sugeridos

1. Criar entidades Room na pasta `data/local/entities/`
2. Criar DAOs na pasta `data/local/dao/`
3. Criar Database Room em `data/local/`
4. Criar repositórios em `data/repository/`
5. Criar use cases em `domain/usecase/`
6. Criar ViewModels em `ui/viewmodel/`
7. Configurar módulos Hilt para prover dependências

---

**Última atualização:** 12 de novembro de 2025

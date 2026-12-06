package com.equipo.sanmarkfood.restaurante.core.di

import com.equipo.sanmarkfood.restaurante.data.repository.AuthRepositoryImpl
import com.equipo.sanmarkfood.restaurante.data.repository.BorradorMenuRepositoryImpl
import com.equipo.sanmarkfood.restaurante.data.repository.DatosInicialesRepositoryImpl
import com.equipo.sanmarkfood.restaurante.data.repository.DispositivosRepositoryImpl
import com.equipo.sanmarkfood.restaurante.data.repository.MenuRepositoryImpl
import com.equipo.sanmarkfood.restaurante.data.repository.DashboardRepositoryImpl
import com.equipo.sanmarkfood.restaurante.data.repository.MetricasRepositoryImpl
import com.equipo.sanmarkfood.restaurante.data.repository.ModeracionRepositoryImpl
import com.equipo.sanmarkfood.restaurante.data.repository.PedidosRepositoryImpl
import com.equipo.sanmarkfood.restaurante.data.repository.ReservasRepositoryImpl
import com.equipo.sanmarkfood.restaurante.data.repository.ResenasRepositoryImpl
import com.equipo.sanmarkfood.restaurante.data.repository.PizarraRepositoryImpl
import com.equipo.sanmarkfood.restaurante.data.repository.LecturaCartaRepositoryImpl
import com.equipo.sanmarkfood.restaurante.data.repository.RestauranteRepositoryImpl
import com.equipo.sanmarkfood.restaurante.data.repository.VerificacionTelefonoRepositoryImpl
import com.equipo.sanmarkfood.restaurante.data.repository.RevisionRepositoryImpl
import com.equipo.sanmarkfood.restaurante.data.repository.SolicitudesRepositoryImpl
import com.equipo.sanmarkfood.restaurante.domain.repository.AuthRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.BorradorMenuRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.DatosInicialesRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.DispositivosRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.MenuRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.DashboardRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.MetricasRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.ModeracionRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.PedidosRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.ReservasRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.ResenasRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.PizarraRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.LecturaCartaRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.RestauranteRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.VerificacionTelefonoRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.RevisionRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.SolicitudesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindRestauranteRepository(impl: RestauranteRepositoryImpl): RestauranteRepository

    @Binds
    @Singleton
    abstract fun bindMenuRepository(impl: MenuRepositoryImpl): MenuRepository

    @Binds
    @Singleton
    abstract fun bindBorradorMenuRepository(impl: BorradorMenuRepositoryImpl): BorradorMenuRepository

    @Binds
    @Singleton
    abstract fun bindPizarraRepository(impl: PizarraRepositoryImpl): PizarraRepository

    @Binds
    @Singleton
    abstract fun bindLecturaCartaRepository(impl: LecturaCartaRepositoryImpl): LecturaCartaRepository

    @Binds
    @Singleton
    abstract fun bindVerificacionTelefonoRepository(
        impl: VerificacionTelefonoRepositoryImpl
    ): VerificacionTelefonoRepository

    @Binds
    @Singleton
    abstract fun bindSolicitudesRepository(impl: SolicitudesRepositoryImpl): SolicitudesRepository

    @Binds
    @Singleton
    abstract fun bindRevisionRepository(impl: RevisionRepositoryImpl): RevisionRepository

    @Binds
    @Singleton
    abstract fun bindDispositivosRepository(impl: DispositivosRepositoryImpl): DispositivosRepository

    @Binds
    @Singleton
    abstract fun bindPedidosRepository(impl: PedidosRepositoryImpl): PedidosRepository

    @Binds
    @Singleton
    abstract fun bindMetricasRepository(impl: MetricasRepositoryImpl): MetricasRepository

    @Binds
    @Singleton
    abstract fun bindReservasRepository(impl: ReservasRepositoryImpl): ReservasRepository

    @Binds
    @Singleton
    abstract fun bindResenasRepository(impl: ResenasRepositoryImpl): ResenasRepository

    @Binds
    @Singleton
    abstract fun bindDatosInicialesRepository(impl: DatosInicialesRepositoryImpl): DatosInicialesRepository

    @Binds
    @Singleton
    abstract fun bindDashboardRepository(impl: DashboardRepositoryImpl): DashboardRepository

    @Binds
    @Singleton
    abstract fun bindModeracionRepository(impl: ModeracionRepositoryImpl): ModeracionRepository
}

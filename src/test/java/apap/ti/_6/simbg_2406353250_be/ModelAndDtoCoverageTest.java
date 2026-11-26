package apap.ti._6.simbg_2406353250_be;

import org.junit.jupiter.api.Test;
import java.beans.*;
import java.lang.reflect.*;
import java.time.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Contract tests for the project's Lombok-backed model and DTO beans.
 * The test deliberately exercises their public constructors, accessors,
 * mutators and builder methods rather than asserting implementation details.
 */
class ModelAndDtoCoverageTest {

    private static final List<String> TYPES = List.of(
            "apap.ti._6.simbg_2406353250_be.models.BahanBaku",
            "apap.ti._6.simbg_2406353250_be.models.BaseEntity",
            "apap.ti._6.simbg_2406353250_be.models.KelompokSasaran",
            "apap.ti._6.simbg_2406353250_be.models.MenuSiklus",
            "apap.ti._6.simbg_2406353250_be.models.Resep",
            "apap.ti._6.simbg_2406353250_be.models.ResepBahan",
            "apap.ti._6.simbg_2406353250_be.dto.requests.bahanbaku.CreateBahanBakuRequest",
            "apap.ti._6.simbg_2406353250_be.dto.requests.bahanbaku.UpdateBahanBakuRequest",
            "apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.AjukanMenuSiklusRequest",
            "apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.CreateMenuSiklusRequest",
            "apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.ReviewMenuSiklusRequest",
            "apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.UpdateSekolahTujuanRequest",
            "apap.ti._6.simbg_2406353250_be.dto.requests.resep.CreateResepRequest",
            "apap.ti._6.simbg_2406353250_be.dto.requests.resep.UpdateResepRequest",
            "apap.ti._6.simbg_2406353250_be.dto.requests.resepbahan.CreateResepBahanRequest",
            "apap.ti._6.simbg_2406353250_be.dto.requests.resepbahan.UpdateResepBahanRequest",
            "apap.ti._6.simbg_2406353250_be.dto.responses.BaseResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.bahanbaku.BahanBakuResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.home.HomeResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.internal.BahanBakuInternalResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.internal.InternalMenuNamaResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.internal.InternalMenuSiklusResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.internal.KebutuhanBahanResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.internal.MenuSiklusInternalResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.internal.NamaMenuResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.kelompoksasaran.KelompokSasaranResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus.MenuSiklusResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus.StatistikMenuResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.resep.ResepResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.resepbahan.ResepBahanResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.ExternalResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.RekapPenerimaResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.SekolahResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.SekolahTujuanResponse",
            "apap.ti._6.simbg_2406353250_be.dto.responses.stok.StokItem",
            "apap.ti._6.simbg_2406353250_be.dto.responses.internal.KebutuhanBahanResponse$Bahan"
    );

    @Test
    void beanAccessorsAndMutatorsAreCallableForEveryModelAndDto() throws Exception {
        for (String typeName : TYPES) {
            Class<?> type = Class.forName(typeName);
            if (Modifier.isAbstract(type.getModifiers())) continue;
            if (type.isRecord()) {
                RecordComponent[] components = type.getRecordComponents();
                Class<?>[] parameterTypes = Arrays.stream(components)
                        .map(RecordComponent::getType).toArray(Class<?>[]::new);
                Object[] values = Arrays.stream(parameterTypes).map(ModelAndDtoCoverageTest::sampleValue)
                        .toArray();
                Constructor<?> constructor = type.getDeclaredConstructor(parameterTypes);
                Object record = constructor.newInstance(values);
                for (RecordComponent component : components) {
                    assertDoesNotThrow(() -> component.getAccessor().invoke(record));
                }
                continue;
            }
            Object bean = type.getDeclaredConstructor().newInstance();
            for (PropertyDescriptor property : Introspector.getBeanInfo(type, Object.class).getPropertyDescriptors()) {
                Method write = property.getWriteMethod();
                Method read = property.getReadMethod();
                if (write == null || read == null) continue;
                Object value = sampleValue(property.getPropertyType());
                write.invoke(bean, value);
                Object actual = read.invoke(bean);
                if (value instanceof List<?>) {
                    assertNotNull(actual, typeName + "." + property.getName());
                } else {
                    assertEquals(value, actual, typeName + "." + property.getName());
                }
            }
        }
    }

    @Test
    void lombokBuildersCanBeUsedForEveryBuilderBackedModelAndDto() throws Exception {
        for (String typeName : TYPES) {
            Class<?> type = Class.forName(typeName);
            Method builderFactory;
            try {
                builderFactory = type.getMethod("builder");
            } catch (NoSuchMethodException ignored) {
                continue;
            }
            Object builder = builderFactory.invoke(null);
            for (Method method : builder.getClass().getMethods()) {
                if (method.getDeclaringClass() == Object.class
                        || method.getName().equals("build")
                        || method.getParameterCount() != 1
                        || Modifier.isStatic(method.getModifiers())) continue;
                method.invoke(builder, sampleValue(method.getParameterTypes()[0]));
            }
            Method build = Arrays.stream(builder.getClass().getMethods())
                    .filter(m -> m.getName().equals("build") && m.getParameterCount() == 0)
                    .findFirst().orElseThrow();
            assertNotNull(build.invoke(builder), typeName + " builder");
        }
    }


    @Test
    void dataGeneratedObjectMethodsAreCallable() throws Exception {
        for (String typeName : TYPES) {
            Class<?> type = Class.forName(typeName);
            if (Modifier.isAbstract(type.getModifiers()) || type.isRecord()) continue;
            Object bean = type.getDeclaredConstructor().newInstance();
            for (PropertyDescriptor property : Introspector.getBeanInfo(type, Object.class).getPropertyDescriptors()) {
                Method write = property.getWriteMethod();
                if (write != null) write.invoke(bean, sampleValue(property.getPropertyType()));
            }
            for (String methodName : List.of("equals", "hashCode", "toString")) {
                try {
                    Method method = methodName.equals("equals")
                            ? type.getMethod(methodName, Object.class)
                            : type.getMethod(methodName);
                    if (methodName.equals("equals")) assertEquals(Boolean.TRUE, method.invoke(bean, bean));
                    else assertNotNull(method.invoke(bean));
                } catch (NoSuchMethodException ignored) {
                    // Class tersebut memang tidak mendeklarasikan method Lombok/Data.
                }
            }
        }
    }

    @Test
    void baseEntityLifecycleCallbacksSetAuditTimestamps() throws Exception {
        apap.ti._6.simbg_2406353250_be.models.BahanBaku entity =
                apap.ti._6.simbg_2406353250_be.models.BahanBaku.builder().build();
        Class<?> base = apap.ti._6.simbg_2406353250_be.models.BaseEntity.class;
        Method onCreate = base.getDeclaredMethod("onCreate");
        onCreate.setAccessible(true);
        onCreate.invoke(entity);
        assertNotNull(entity.getCreatedAt());
        assertNotNull(entity.getUpdatedAt());

        Method onUpdate = base.getDeclaredMethod("onUpdate");
        onUpdate.setAccessible(true);
        onUpdate.invoke(entity);
        assertNotNull(entity.getUpdatedAt());
    }

    private static Object sampleValue(Class<?> type) {
        if (!type.isPrimitive()) {
            if (type == String.class) return "sample";
            if (type == Integer.class) return 1;
            if (type == Long.class) return 1L;
            if (type == Double.class) return 1.0d;
            if (type == Float.class) return 1.0f;
            if (type == Boolean.class) return Boolean.TRUE;
            if (type == LocalDate.class) return LocalDate.of(2026, 1, 1);
            if (type == LocalDateTime.class) return LocalDateTime.of(2026, 1, 1, 10, 0);
            if (type == List.class || Collection.class.isAssignableFrom(type)) return new ArrayList<>();
            if (type == Set.class) return new HashSet<>();
            return null;
        }
        if (type == boolean.class) return true;
        if (type == int.class) return 1;
        if (type == long.class) return 1L;
        if (type == double.class) return 1.0d;
        if (type == float.class) return 1.0f;
        if (type == short.class) return (short) 1;
        if (type == byte.class) return (byte) 1;
        if (type == char.class) return 'x';
        return null;
    }
}

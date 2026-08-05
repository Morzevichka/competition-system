<script setup lang="ts">
const model = defineModel<string>({
  default: ''
})

type Item = {
  id: string;
  name: string;
};

const props = defineProps<{
  items: Item[]
  availableItems?: Item[]
  placeholder?: string
}>()

const displayItems = computed(() =>
  props.availableItems ?? props.items
)

const selectedItem = computed({
  get: () => displayItems.value.find(i => i.id === model.value) ?? null,
  set: (item: Item | null) => {
    model.value = item?.id ?? '';
  }
});

const query = ref<string>('');

const filteredItems = computed(() => {
  if (!query.value) return displayItems.value;

  return displayItems.value.filter(item =>
    item.name.toLowerCase().includes(query.value.toLowerCase())
  )
})
</script>

<template>
  <HeadlessCombobox v-model="selectedItem">
    <div class="relative w-full">

      <HeadlessComboboxInput :display-value="(item: unknown) => {
        const value = item as Item | null;
        return value?.name ?? ''
      }" @change="query = ($event.target as HTMLInputElement).value" :placeholder="placeholder" 
        class="w-full rounded-lg
          bg-surface-container
          border border-outline-variant/40
          px-3 py-2 
          text-on-surface
          focus:outline-none
          focus:ring-1
        focus:ring-primary-container"
        :class="model ? 'pr-14' : ''"
      />

      <div class="absolute inset-y-0 right-0 flex items-center pr-2">

        <button v-if="model" type="button" @click.stop="model = ''" class="text-on-surface-variant hover:text-primary flex items-center">
          <Icon name="material-symbols:close" class="text-xl" />
        </button>

        <HeadlessComboboxButton>
          <Icon name="material-symbols:keyboard-arrow-down-rounded" class="text-2xl flex items-center" />
        </HeadlessComboboxButton>

      </div>

      <Transition enter-active-class="transition duration-150" enter-from-class="opacity-0 scale-95"
        enter-to-class="opacity-100 scale-100" leave-active-class="transition duration-100"
        leave-from-class="opacity-100 scale-100" leave-to-class="opacity-0 scale-95">
        <HeadlessComboboxOptions class="absolute z-50 mt-2 max-h-60 w-full overflow-auto rounded-lg
                 bg-surface-container-high border border-outline-variant/40 shadow-xl">
          <HeadlessComboboxOption v-for="item in filteredItems" :key="item.id" :value="item"
            v-slot="{ active, selected }">
            <li class="cursor-pointer px-4 py-3" :class="{
              'bg-surface-container-highest': active,
              'font-semibold': selected
            }">
              {{ item.name }}
            </li>
          </HeadlessComboboxOption>

          <div v-if="filteredItems.length === 0" class="px-4 py-3 text-on-surface-variant">
            Ничего не найдено
          </div>
        </HeadlessComboboxOptions>
      </Transition>

    </div>
  </HeadlessCombobox>
</template>

<style scoped>
input:-webkit-autofill,
input:-webkit-autofill:hover,
input:-webkit-autofill:focus,
input:-webkit-autofill:active {
    -webkit-text-fill-color: #b9cacb;
    -webkit-box-shadow: 0 0 0 1000px #1f1e2b inset;
    box-shadow: 0 0 0 1000px #1f1e2b inset;
    transition: background-color 9999s ease-in-out 0s;
}
</style>
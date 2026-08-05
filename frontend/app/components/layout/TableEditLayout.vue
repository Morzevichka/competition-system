<template>
    <section class="w-full">
        <div class="mx-auto w-full max-w-7xl px-4 sm:px-6 lg:px-8 flex flex-col gap-4">
            <slot name="edit" />
            <slot name="table" />
        </div>
    </section>
</template>